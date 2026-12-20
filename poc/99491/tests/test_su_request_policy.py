"""Guard the OneSU feature policy: unknown app su requests are denied silently
(su_request=0), matching KernelSU-Next's behaviour without its request gate."""

from pathlib import Path
import unittest


SOURCE = Path(__file__).parents[1] / "src" / "endgame_s26u.c"


class SuRequestPolicyTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.source = SOURCE.read_text(encoding="utf-8")
        cls.stage = cls.source.split("static int stage_install(void)", 1)[1].split(
            "/* Read the kernel ring buffer", 1
        )[0]
        cls.finalize = cls.source.split("static int finalize_feature_config(void)", 1)[1].split(
            "static int stage_install(void)", 1
        )[0]
        cls.snapshot = cls.source.split("static int restore_feature_snapshot(void)", 1)[1].split(
            "static int finalize_feature_config(void)", 1
        )[0]

    def test_su_requests_disabled_and_saved_before_late_load(self):
        late_load = self.stage.index("ksud late-load")
        self.assertLess(self.stage.index("feature set su_request 0"), late_load)
        self.assertLess(self.stage.index("feature save"), late_load)

    def test_stage_setup_does_not_reenable_su_requests(self):
        self.assertNotIn("feature set su_request 1", self.stage)

    def test_finalize_keeps_unknown_app_requests_denied(self):
        deny = self.finalize.index("feature set su_request 0")
        save = self.finalize.index("feature save")
        self.assertLess(deny, save)

    def test_snapshot_restore_loads_saved_config(self):
        self.assertIn("cp -f /data/adb/ksu/.feature_config.1root.bak", self.snapshot)
        self.assertIn("feature load", self.snapshot)
        self.assertIn("rm -f /data/adb/ksu/.feature_config.1root.bak", self.snapshot)


if __name__ == "__main__":
    unittest.main()
