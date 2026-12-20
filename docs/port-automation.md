# Port automation: image → profile entry

`tools/port/port.py` turns one boot image into everything the exploit needs for
a new build, and `tools/port/port-manifest.json` is the contract: every field in
`struct cve98260_profile`, where it comes from, and what can only be proven on
hardware. This is the same derivation that produced the S26 Ultra entry, run as
a command instead of by hand.

It also handles the KernelSU manager half: given the manager APK that is
installed on the device, it extracts the `kernelsu.ko` for this kernel's KMI
from `libksud.so` and builds the `ko-syms-<release>.txt` table from the image's
kallsyms. Nothing in the manager is rebuilt; a manager runs on every device with
the same KMI, so only the per-build symbol table changes.

The result is reproducible: deriving the committed S26 Ultra image again gives
byte-identical values to the hand-written entry (`timer_site 0x…37c748`,
`task_low21 0x1a6558`, `cred_low21 0x13d6b0`, `kdp_ro_cred 1`, Defex
`0x…a33a60`, …).

## What it derives

| Group | Fields | Source |
|---|---|---|
| Identity | `release` | `Linux version` string in the image (or `--release`) |
| Timer filter | `timer_site`, `timer_low21` | first allocator `bl` inside `alloc_posix_timer()` (fallback `do_timer_create()`), masked to 21 bits |
| Task filter | `task_low21` | first allocator `bl` inside `copy_process()`, masked |
| Cred filter | `cred_low21` | first allocator `bl` inside `prepare_creds()`, masked |
| Globals | `selinux_state`, `root_user`, `init_user_ns`, `init_groups`, `init_ucounts` | kallsyms dump |
| Layout | `timer_alloc`, `cred_req`, `cred_alloc`, `off_task_cred`, `cred_uid_off` | KMI defaults (overridable) |
| Samsung | `kdp_ro_cred` | embedded IKCONFIG (`CONFIG_KDP=y`) |
| Defex | `defex_creds_fast_hash` | kallsyms `creds_fast_hash` (0 if absent) |
| Trace ids | `trace_*` | left 0 = probe at runtime |
| Manager module | `kernelsu.ko` for this KMI | extracted from `libksud.so` in `--manager-apk`, or given with `--manager-ko` |
| Module table | `ko-syms-<release>.txt` | every `SHN_UNDEF` symbol of that module resolved from the kallsyms dump |

`kdp_ro_cred` falls back to `1` (Samsung) with a warning when the image has no
embedded config; the manifest lists this and the other items as
*not derivable statically*.

## Run it

```sh
# 1. A kallsyms dump for the exact build. Either the extractor's `dump`
#    helper (boot image) or a rooted `cat /proc/kallsyms`:
dump input/boot.img > out/<dev>/kallsyms.txt

# 2. Derive, write the entry, and install the manager table in one step:
python3 tools/port/port.py derive \
    --image prebuilt/<dev>/boot.img \
    --kallsyms out/<dev>/kallsyms.txt \
    --manager-apk ~/KernelSU-Next-<version>.apk \
    --label "SM-XXXX <BUILD> <kernel> (verified)" \
    --out out/<dev>/port --apply
```

`--manager-apk` opens the installed manager, finds the arm64 `libksud.so`,
inflates the raw-DEFLATE `kernelsu.ko` streams it embeds, and picks the one
whose `.modinfo` KMI (`android<api>-<major.minor>`) matches the image. It fails
if no module matches or if any undefined symbol is absent from kallsyms.

If you already have the module (for example the manager's release asset
`aarch64_android16-6.12_kernelsu.ko`), pass it with `--manager-ko <ko>` or
`--ko <ko>` instead. Supplying a module and an APK at once is an error.

`--apply` appends the `cve98260_profile` entry to `src/kernel_profile.h` and
copies `ko-syms-<release>.txt` into `app/assets/`. It refuses if that release is
already present, so a firmware re-run cannot duplicate a row.

Outputs in `--out`:

- `port.json` — machine-readable derivation (feed to `port.py check`)
- `PORT.md` — value/source/check table to paste into a PR or `docs/porting.md`
- `profile-entry.c` — the exact table row
- `ko-syms-<release>.txt` — module relocation table for that kernel
- `manager/kernelsu.ko` — the module chosen from the manager APK (the same KMI
  asset `ksud debug extract-binary` pulls from that manager version), plus its
  sha256/vermagic in `PORT.md`

## The manager module

A KernelSU manager is not rebuilt per device. The APK embeds one `kernelsu.ko`
per KMI (rust-embed + include-flate: each file is a raw DEFLATE stream inside
`libksud.so`), and `ksud`/`ko_patch` resolves that module's undefined symbols
against the running kernel. The only per-build artefacts are therefore:

1. the right KMI module, and
2. `ko-syms-<release>.txt`, generated from this build's kallsyms.

`port.py` does both. It parses each inflated ELF's `.modinfo` (`name=kernelsu`,
`vermagic=<major.minor>…`), keeps only modules for the image's major.minor and,
when the vermagic spells out `-androidNN-`, for the image's Android release. A
vermagic without that marker is shared by every release on the KMI, so it is
accepted as a fallback; a module that names a different release never is.
Several equally good modules are an error, not a guess. `ko-syms.py` then fails
if even one undefined symbol is missing, which is the check that catches a
manager update whose module expects a symbol this kernel does not export.

Extraction is reproducible against the manager's own release assets: the
`android16-6.12` module inflated from KernelSU-Next v3.4.2's `libksud.so` is
byte-identical to its published `aarch64_android16-6.12_kernelsu.ko`
(`67c5d9e9…`). The S26 Ultra check is stronger still: taking the OneSU module
out of the APK and rebuilding the table reproduces the committed
`app/assets/ko-syms-6.12.69-….txt` byte for byte.

What this does **not** prove: whether the module's hooks, kprobes and manager
detection work on this vendor kernel (Samsung KDP/Defex, `track_throne`). A
different module version can resolve all symbols and still misbehave. Treat the
port as unverified until the device run below. Also keep the table tied to the
manager package **and version**: the same APK covers every device of one KMI,
but two manager versions can export different symbol sets (the Next v3.4.2
module needs `ksys_unshare`, `ktime_get_with_offset`, `ns_to_timespec64`,
`uts_sem` and `vfree`, none of which the OneSU-built S26 Ultra table contains).

The table in the repo is a union built from the modules of OneSU v3.3.1,
KernelSU-Next v3.4.2 and official KernelSU: 259 symbols, enough for all four
extracted modules to patch with 0 missing. Extra entries are harmless, so the
OneSU run the S26 Ultra was verified with still patches exactly as before.
Re-run `--manager-apk` for a manager whose module needs symbols outside that
union rather than trusting the old file; a new APK/version is still the only
way to ship the result. To rebuild the shipped table from modules you already
extracted:

```sh
python3 tools/port/union-syms.py \
    --kallsyms out/<dev>/kallsyms.txt --release <release> \
    --ko onesu.ko --ko kernelsu-next.ko --ko kernelsu.ko \
    --out app/assets/ko-syms-<release>.txt
```

Layout overrides when the KMI defaults are wrong for a build:

```sh
--timer-alloc 0x100 --cred-req 0xb8 --cred-alloc 0xc0 \
--task-cred 0x900 --cred-uid 8 --text-base 0xffffffc080000000
```

Use `--config <file>` when the image has no `IKCFG_ST`, `--release` when the
image carries no version string, and `--verified` **only after** a device run.

Validate a saved derivation without touching the tree:

```sh
python3 tools/port/port.py check out/<dev>/port/port.json
```

## The workflow

`.github/workflows/adapt-port.yml` runs the whole thing from the Actions tab:
it builds the extractor, confirms the bug is present, dumps kallsyms, derives
the profile, uploads the bundle, and (optionally) commits the entry to a
`port/<release>` branch for review. Inputs:

- `image` — path to the committed `boot.img`/`boot.img.lz4`/`Image`
- `label` — device/build label
- `manager_apk` / `manager_apk_url` — installed manager APK (path or URL);
  `port.py` extracts its KMI `kernelsu.ko` and builds the table
- `ko` — optional already extracted `kernelsu.ko` instead of an APK
- `config`, `release`, `text_base`, layout overrides — optional
- `apply` — commit the result to a branch and open a PR

It never sets `verified = 1`; that is the last manual step.

## What stays manual (and why)

These are in `port-manifest.json` under `not_derivable_statically`:

1. **Runtime verification.** A port is static until a real run ends
   `KSU_CHAIN_OK`, `init_module=0`, and `su -c id` → `uid=0`
   `context=u:r:ksu:s0`, with clean `dmesg`. Only then `verified = 1`.
2. **KDP when there is no embedded config.** Assumed `1` for Samsung; confirm
   the cred path on the device rather than trusting the default.
3. **Defex when `creds_fast_hash` is missing.** Without the symbol the slot
   clear is skipped and the post-exec check may `SIGKILL`; treat as unverified.
4. **Manager source compatibility.** `port.py` extracts the module and proves
   every undefined symbol resolves, but hooks/kprobes/Defex behaviour and
   manager detection still need the device. Re-run the manager step whenever
   the installed manager version changes; the table is keyed to that version,
   not just to the kernel release.
5. **One victim per boot.** The engine can park a zombie; only the device shows
   whether a missed plant parks or panics.

## Why the call sites matter

The exploit filters kmem events by the allocator **return address** (the call
site the trace point records), masked to 21 bits. `port.py` stores the return
address in `timer_site` and the masked value in `*_low21`, which is exactly what
the manual S26 Ultra derivation used. `task_site` is unused by the engine; only
`task_low21` is compared.

Because the addresses come from the image's own kallsyms and instruction
stream, a security-patch OTA that moves them produces a different entry
automatically. A wrong build simply never matches `uname -r`, so the wrong
profile cannot be selected by accident.
