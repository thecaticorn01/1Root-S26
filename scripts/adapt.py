#!/usr/bin/env python3
"""Static adaptation report for CVE-2026-98260.

The exploit profile depends on three allocator call sites inside
do_timer_create, copy_process and prepare_creds, plus the selinux_state and
init_* symbols.  This script disassembles a release's vmlinux.elf, finds the
calls, and prints the values that belong in kernel_profile.h with a status
and the evidence used.

Inputs:
  --release-dir DIR   directory holding vmlinux.elf
  --vmlinux PATH      explicit vmlinux ELF (overrides the release directory)
  --config PATH       explicit kernel config (for the allocation-profiling
                      path); auto-detected from the release directory
  --baseline DIR      previous release directory, for an old/new symbol diff
                      and a call-offset cross-check
  --ko PATH           kernelsu.ko; generate a ko-syms table from its
                      undefined symbols resolved against this vmlinux
  --out DIR           write adaptation.json, ADAPTATION.generated.md,
                      adaptation-symbols.txt and the ko-syms table there
  --json              print the JSON report to stdout
  --release NAME      release string override (otherwise read from the image)

Status values:
  VERIFIED     derived from the ELF and stable for the known-good layout
  CHANGED      derived but differs from the known-good layout or baseline
  UNRESOLVED   required symbol or call site not found
  ASSUMED      derived from a default because the config was unavailable
  RUNTIME      assigned at boot; the profile keeps 0 and probes
  INFO         informational

Exit codes: 0 all required fields verified, 2 something changed or is
unresolved, 3 bad input.  The script never edits kernel_profile.h.
"""

import argparse
import json
import os
import sys

try:
    from elftools.elf.elffile import ELFFile
    from elftools.common.exceptions import ELFError
except ImportError:
    sys.exit("pyelftools is required (pacman -S python-pyelftools)")

try:
    from capstone import Cs, CS_ARCH_ARM64, CS_MODE_ARM, CsError
except ImportError:
    sys.exit("capstone is required (pacman -S python-capstone)")

CVE = "CVE-2026-98260"
LINK_BASE = 0xFFFFFFC080000000
KERNEL_VA_SHIFT = 48
KERNEL_VA_TOP = 0xFFFF
LOW21 = 0x1FFFFF

SYMBOLS = [
    ("selinux_state", "selinux_state"),
    ("root_user", "root_user"),
    ("init_user_ns", "init_user_ns"),
    ("init_groups", "init_groups"),
    ("init_ucounts", "init_ucounts"),
]

CALL_SITES = [
    ("timer_site", "do_timer_create", "kmem_cache_alloc_noprof"),
    ("task_site", "copy_process", "kmem_cache_alloc_node_noprof"),
    ("cred_low21", "prepare_creds", "kmem_cache_alloc_noprof"),
]


def hexv(value):
    return "0x%016x" % value if isinstance(value, int) else str(value)


def is_kernel_va(value):
    return isinstance(value, int) and value != 0 and \
        (value >> KERNEL_VA_SHIFT) == KERNEL_VA_TOP


def find_config(release_dir, vmlinux):
    dirs = []
    if release_dir:
        dirs.append(release_dir)
    vdir = os.path.dirname(os.path.abspath(vmlinux))
    if vdir not in dirs:
        dirs.append(vdir)
    for directory in dirs:
        try:
            names = sorted(os.listdir(directory))
        except OSError:
            continue
        for name in names:
            if name == "config" or name == ".config" or \
                    name.startswith("config-"):
                path = os.path.join(directory, name)
                if os.path.isfile(path):
                    return path
    return None


def mem_alloc_mode(path):
    """Return off, untagged, tagged, or None when the config is missing."""
    if not path:
        return None
    try:
        text = open(path, "r", errors="replace").read()
    except OSError:
        return None
    lines = [line.strip() for line in text.splitlines()]
    if "CONFIG_MEM_ALLOC_PROFILING=y" not in lines:
        return "off"
    if "CONFIG_MEM_ALLOC_PROFILING_ENABLED_BY_DEFAULT=y" in lines:
        return "tagged"
    return "untagged"


class Parser(argparse.ArgumentParser):
    def error(self, message):
        self.print_usage(sys.stderr)
        self.exit(3, "%s: error: %s\n" % (self.prog, message))


class Elf:
    def __init__(self, path):
        self.path = path
        self.f = open(path, "rb")
        self.elf = ELFFile(self.f)
        self.symtab = self.elf.get_section_by_name(".symtab")
        self.symbols = {}
        self.symbol_order = []
        if self.symtab is not None:
            for sym in self.symtab.iter_symbols():
                if sym.name and sym["st_shndx"] != "SHN_UNDEF":
                    if sym.name not in self.symbols:
                        self.symbols[sym.name] = sym["st_value"]
                        self.symbol_order.append(sym["st_value"])
            self.symbol_order.sort()
        self.segments = [
            seg for seg in self.elf.iter_segments()
            if seg["p_type"] == "PT_LOAD"
        ]

    def close(self):
        self.f.close()

    def data(self):
        self.f.seek(0)
        return self.f.read()

    def read(self, vaddr, length):
        for seg in self.segments:
            start = seg["p_vaddr"]
            end = start + seg["p_filesz"]
            if start <= vaddr and vaddr + length <= end:
                self.f.seek(seg["p_offset"] + (vaddr - start))
                return self.f.read(length)
        return None

    def function_bytes(self, name, max_size=0x4000):
        addr = self.symbols.get(name)
        if addr is None:
            return None, None
        end = None
        for value in self.symbol_order:
            if value > addr:
                end = value
                break
        if end is None or end > addr + max_size:
            end = addr + max_size
        return addr, self.read(addr, end - addr)


def find_release(elf):
    data = elf.data()
    marker = b"Linux version "
    pos = data.find(marker)
    if pos < 0:
        return None
    chunk = data[pos + len(marker):pos + len(marker) + 128]
    release = chunk.split(b" ", 1)[0].decode("ascii", "replace")
    return release or None


def branch_target(op_str):
    text = op_str.strip()
    if not text:
        return None
    if "#" in text:
        text = text.split("#", 1)[1]
    text = text.strip()
    try:
        return int(text, 16)
    except ValueError:
        return None


def find_calls(elf, func, target_name):
    addr, code = elf.function_bytes(func)
    target = elf.symbols.get(target_name)
    if addr is None or code is None or target is None:
        return addr, target, []
    md = Cs(CS_ARCH_ARM64, CS_MODE_ARM)
    calls = []
    try:
        for ins in md.disasm(code, addr):
            if ins.mnemonic == "bl" and branch_target(ins.op_str) == target:
                calls.append(ins.address + 4)
    except CsError:
        pass
    return addr, target, calls


def add(fields, name, value, status, evidence):
    fields.append({
        "name": name,
        "value": value,
        "status": status,
        "evidence": evidence,
    })


def collect(elf, baseline_elf=None, mode=None, baseline_mode=None,
            config_path=None):
    fields = []
    if mode is None:
        add(fields, "mem_alloc_profiling", "unknown", "ASSUMED",
            "config not found; assuming the untagged allocation call")
    else:
        add(fields, "mem_alloc_profiling", mode, "VERIFIED",
            "from %s" % (config_path or "kernel config"))

    for field_name, func, target in CALL_SITES:
        addr, target_addr, calls = find_calls(elf, func, target)
        if addr is None:
            add(fields, field_name, None, "UNRESOLVED",
                "symbol %s missing" % func)
            continue
        if target_addr is None:
            add(fields, field_name, None, "UNRESOLVED",
                "allocator symbol %s missing" % target)
            continue
        if not calls:
            add(fields, field_name, None, "UNRESOLVED",
                "no bl to %s in %s" % (target, func))
            continue

        # The first call is the untagged allocation; when allocation
        # profiling is enabled by default the kernel takes the second
        # (tagged) call and the tracepoint return address changes.
        if len(calls) > 1:
            add(fields, field_name + "_all",
                ", ".join(hexv(c) for c in calls), "INFO",
                "all return sites to %s in %s; the later entry is the "
                "allocation-profiling tagged variant" % (target, func))
        if mode == "tagged":
            if len(calls) < 2:
                add(fields, field_name, None, "UNRESOLVED",
                    "tagged mode but only one allocation call in %s" % func)
                continue
            ret_site = calls[1]
            site_note = "tagged variant, profiling enabled by default"
        else:
            ret_site = calls[0]
            site_note = "untagged call"

        offset = ret_site - addr
        base_offset = None
        if baseline_elf is not None:
            b_addr, _b_target, b_calls = find_calls(baseline_elf, func, target)
            if b_addr is not None and b_calls:
                b_index = 1 if baseline_mode == "tagged" else 0
                if len(b_calls) > b_index:
                    base_offset = b_calls[b_index] - b_addr

        if base_offset is not None and base_offset != offset:
            status = "CHANGED"
            detail = "%s+0x%x bl %s (%s); baseline call offset +0x%x" % (
                func, offset - 4, target, site_note, base_offset - 4)
        elif base_offset is not None:
            status = "VERIFIED"
            detail = "%s+0x%x bl %s (%s, same call offset as baseline)" % (
                func, offset - 4, target, site_note)
        elif mode is None:
            status = "ASSUMED"
            detail = "%s+0x%x bl %s (%s; config missing)" % (
                func, offset - 4, target, site_note)
        else:
            status = "VERIFIED"
            detail = "%s+0x%x bl %s (%s; no baseline cross-check)" % (
                func, offset - 4, target, site_note)

        if field_name == "cred_low21":
            add(fields, field_name, "0x%x" % (ret_site & LOW21), status,
                detail + ", ret & 0x1fffff")
        else:
            add(fields, field_name, hexv(ret_site), status, detail)
            add(fields, field_name.replace("site", "low21"),
                "0x%x" % (ret_site & LOW21), status,
                "return address & 0x1fffff")

    for name, symbol in SYMBOLS:
        value = elf.symbols.get(symbol)
        if value is None:
            add(fields, name, None, "UNRESOLVED", "symtab %s missing" % symbol)
        elif not is_kernel_va(value):
            add(fields, name, hexv(value), "UNRESOLVED",
                "symtab %s has a non-kernel value" % symbol)
        else:
            add(fields, name, hexv(value), "VERIFIED", "symtab %s" % symbol)

    text = elf.symbols.get("_text")
    if text is None:
        add(fields, "_text", None, "UNRESOLVED", "symtab _text missing")
    elif text == LINK_BASE:
        add(fields, "_text", hexv(text), "VERIFIED", "link base as expected")
    else:
        add(fields, "_text", hexv(text), "CHANGED",
            "link base differs from 0x%016x" % LINK_BASE)

    for name in ("trace_kmem_alloc", "trace_kmalloc",
                 "trace_mm_page_free", "trace_mm_page_alloc"):
        add(fields, name, 0, "RUNTIME",
            "boot-assigned trace event ID; keep 0 and probe")
    return fields


# Allocator/layout values that the ELF cannot supply on its own.  The defaults
# are the 6.12 GKI layout used by the verified profiles; a 6.1 port (cred uid at
# 0x4, task->cred at 0x838) must pass them explicitly.
LAYOUT_DEFAULTS = [
    ("timer_alloc", 0x100),
    ("cred_req", 0xb8),
    ("cred_alloc", 0xc0),
    ("off_task_cred", 0x900),
    ("cred_uid_off", 8),
    ("kdp_ro_cred", 0),
    ("defex_creds_fast_hash", 0),
]


def layout_from_args(args):
    layout = {}
    fields = []
    defaulted = []
    for name, default in LAYOUT_DEFAULTS:
        value = getattr(args, name)
        if value is None:
            value = default
            status = "ASSUMED"
            evidence = "6.12 GKI default; confirm with BTF/slabinfo on 6.1"
            defaulted.append(name)
        else:
            status = "VERIFIED"
            evidence = "provided on the command line"
        layout[name] = value
        fields.append({
            "name": name,
            "value": "0x%x" % value,
            "status": status,
            "evidence": evidence,
        })
    return layout, fields, defaulted


def value_of(fields, name):
    for field in fields:
        if field["name"] == name and field["status"] in \
                ("VERIFIED", "CHANGED", "ASSUMED"):
            return field["value"]
    return None


def build_snippet(release, fields, label=None, layout=None, layout_defaulted=None):
    def val(name):
        return value_of(fields, name)

    def emit(value):
        if value is None:
            return "0x0ULL /* UNRESOLVED */"
        if isinstance(value, int):
            return "0x%xULL" % value
        return "%sULL" % value

    def hexu(value):
        return "0x%x" % value

    layout = layout or {}
    device = label or "YLP-W00"
    unresolved = any(val(name) is None for name in (
        "timer_site", "task_site", "selinux_state",
        "root_user", "init_user_ns", "init_groups", "init_ucounts"))
    lines = []
    if unresolved:
        lines.append("    /* WARNING: unresolved fields are placeholders; "
                     "do not use this entry. */")
    if layout_defaulted:
        lines.append("    /* WARNING: layout defaults assumed (%s); verify before "
                     "use. */" % ", ".join(layout_defaulted))
    lines += [
        "    {",
        '        "%s",' % release,
        '        "%s %s (static adaptation; runtime pending)",' % (
            device, release),
        "        0,",
        "        0, 0, 0, 0,",
        "        %s, %s," % (emit(val("timer_site")), emit(val("timer_low21"))),
        "        %s, %s," % (emit(val("task_site")), emit(val("task_low21"))),
        "        %s," % emit(val("cred_low21")),
        "        %s," % emit(val("selinux_state")),
        "        %s," % emit(val("root_user")),
        "        %s," % emit(val("init_user_ns")),
        "        %s," % emit(val("init_groups")),
        "        %s," % emit(val("init_ucounts")),
        "        %s, %s, %s, %s, %d, %d," % (
            emit(layout.get("timer_alloc")),
            hexu(layout.get("cred_req", 0)),
            hexu(layout.get("cred_alloc", 0)),
            hexu(layout.get("off_task_cred", 0)),
            layout.get("cred_uid_off", 0),
            layout.get("kdp_ro_cred", 0)),
        "        %s," % emit(layout.get("defex_creds_fast_hash")),
        "    },",
    ]
    return "\n".join(lines)


def symbol_diff(elf, baseline_elf):
    if baseline_elf is None:
        return []
    rows = []
    names = [s for _n, s in SYMBOLS]
    names += ["do_timer_create", "copy_process", "prepare_creds",
              "kmem_cache_alloc_noprof", "kmem_cache_alloc_node_noprof"]
    for symbol in names:
        old = baseline_elf.symbols.get(symbol)
        new = elf.symbols.get(symbol)
        if old is None and new is None:
            continue
        rows.append("%-32s old=%-18s new=%-18s" %
                    (symbol, hexv(old) if old is not None else "-",
                     hexv(new) if new is not None else "-"))
    return rows


def generate_ko_syms(symbols, ko_path):
    ko = Elf(ko_path)
    symtab = ko.symtab
    if symtab is None:
        ko.close()
        raise ValueError("ko has no .symtab: %s" % ko_path)
    wanted = []
    seen = set()
    for sym in symtab.iter_symbols():
        if not sym.name or sym.name in seen:
            continue
        if sym["st_shndx"] == "SHN_UNDEF":
            wanted.append(sym.name)
            seen.add(sym.name)
    ko.close()
    # ko_patch appends an init_cred undefined symbol and rewrites the
    # track_throne relocation to use it, so the table must carry it even
    # though the stock manager module does not reference it.
    if "init_cred" not in seen:
        wanted.append("init_cred")

    entries = []
    missing = []
    for name in wanted:
        addr = symbols.get(name)
        if addr is None:
            missing.append(name)
        else:
            entries.append("%s 0x%x" % (name, addr))
    return entries, missing


def app_table_name(release):
    return "ko-syms-%s.txt" % release


def print_report(release, release_source, elf_path, fields, snippet, diff,
                 kosyms, ko_error, out_dir):
    print("%s static adaptation report" % CVE)
    print("release: %s (%s)" % (release, release_source))
    print("vmlinux: %s" % elf_path)
    print()
    print("%-34s %-20s %-11s %s" % ("FIELD", "VALUE", "STATUS", "EVIDENCE"))
    for field in fields:
        value = field["value"] if field["value"] is not None else "-"
        print("%-34s %-20s %-11s %s" %
              (field["name"], value, field["status"], field["evidence"]))
    print()
    print("Suggested table entry (review before applying):")
    print(snippet)
    if diff:
        print()
        print("Symbol diff against baseline:")
        for row in diff:
            print("  " + row)
    if kosyms is not None:
        entries, missing = kosyms
        print()
        print("ko-syms: PATCHED=%d MISSING=%d" % (len(entries), len(missing)))
        for name in missing:
            print("  missing: %s" % name)
        print("app table name: %s (rename the generated file when deploying)"
              % app_table_name(release))
        if out_dir is None:
            print("ko-syms table not written (no --out)")
    if ko_error:
        print("ko-syms error: %s" % ko_error)
    assumed = [f for f in fields if f["status"] == "ASSUMED"]
    if assumed:
        print()
        print("Assumed values (verify against the kernel config):")
        for field in assumed:
            print("  %s: %s" % (field["name"], field["evidence"]))
    bad = [f for f in fields
           if f["status"] in ("UNRESOLVED", "CHANGED")]
    if bad:
        print()
        print("%d field(s) need attention; do not paste unresolved fields." %
              len(bad))


def write_outputs(out_dir, report, kosyms):
    os.makedirs(out_dir, exist_ok=True)
    with open(os.path.join(out_dir, "adaptation.json"), "w") as f:
        json.dump(report, f, indent=2)
        f.write("\n")
    md = []
    md.append("# %s adaptation report" % CVE)
    md.append("")
    md.append("- release: `%s` (%s)" % (report["release"],
                                        report["release_source"]))
    md.append("- vmlinux: `%s`" % report["vmlinux"])
    md.append("- config: `%s`" % (report["config"] or "not provided"))
    md.append("")
    md.append("| field | value | status | evidence |")
    md.append("|---|---|---|---|")
    for field in report["fields"]:
        value = field["value"] if field["value"] is not None else "-"
        md.append("| `%s` | `%s` | %s | %s |" %
                  (field["name"], value, field["status"], field["evidence"]))
    md.append("")
    md.append("```c")
    md.append(report["snippet"])
    md.append("```")
    if report["symbol_diff"]:
        md.append("")
        md.append("```")
        md.extend(report["symbol_diff"])
        md.append("```")
    if report.get("kosyms"):
        md.append("")
        md.append("ko-syms: PATCHED=%d MISSING=%d" %
                  (report["kosyms"]["patched"], report["kosyms"]["missing"]))
        md.append("app table name: `%s`" % app_table_name(report["release"]))
    md.append("")
    with open(os.path.join(out_dir, "ADAPTATION.generated.md"), "w") as f:
        f.write("\n".join(md))
    with open(os.path.join(out_dir, "adaptation-symbols.txt"), "w") as f:
        if report["symbol_diff"]:
            f.write("\n".join(report["symbol_diff"]) + "\n")
        else:
            f.write("# no --baseline provided; no symbol diff\n")
    if kosyms is not None:
        entries, _missing = kosyms
        name = "ko-syms-%s.txt" % report["release"]
        header = [
            "# format: 1",
            "# kernel_release: %s" % report["release"],
            "# symbol_count: %d" % len(entries),
            "# note: link-time VAs; ko_patch adds the boot slide; "
            "init_cred is appended by ko_patch",
        ]
        with open(os.path.join(out_dir, name), "w") as f:
            f.write("\n".join(header + entries) + ("\n" if entries else ""))


def main():
    parser = Parser(description="Static adaptation report for %s" % CVE)
    parser.add_argument("--release-dir",
                        help="kernel release directory (vmlinux.elf)")
    parser.add_argument("--vmlinux", help="explicit vmlinux ELF")
    parser.add_argument("--config", help="explicit kernel config file")
    parser.add_argument("--baseline", help="baseline release directory")
    parser.add_argument("--ko", help="kernelsu.ko for ko-syms generation")
    parser.add_argument("--out", help="write reports and ko-syms here")
    parser.add_argument("--json", action="store_true",
                        help="print the JSON report to stdout")
    parser.add_argument("--release", help="release string override")
    parser.add_argument("--label",
                        help="device label for the generated entry "
                             "(default: YLP-W00)")
    parser.add_argument("--timer-alloc", type=lambda s: int(s, 0),
                        help="k_itimer object size (default 0x100)")
    parser.add_argument("--cred-req", type=lambda s: int(s, 0),
                        help="cred_jar bytes_req (default 0xb8)")
    parser.add_argument("--cred-alloc", type=lambda s: int(s, 0),
                        help="cred_jar bytes_alloc (default 0xc0)")
    parser.add_argument("--off-task-cred", type=lambda s: int(s, 0),
                        help="task_struct->cred offset (default 0x900)")
    parser.add_argument("--cred-uid-off", type=lambda s: int(s, 0),
                        help="cred->uid offset, 4 on 6.1 and 8 on 6.12 "
                             "(default 8)")
    parser.add_argument("--kdp-ro-cred", type=lambda s: int(s, 0),
                        help="1 when KDP keeps committed creds in "
                             "cred_jar_ro (Samsung; default 0)")
    parser.add_argument("--defex-fast-hash", dest="defex_creds_fast_hash",
                        type=lambda s: int(s, 0),
                        help="address of Defex creds_fast_hash[] "
                             "(default 0: no Defex write)")
    args = parser.parse_args()

    release_dir = None
    if args.release_dir:
        release_dir = os.path.abspath(args.release_dir)
        vmlinux = args.vmlinux or os.path.join(release_dir, "vmlinux.elf")
    elif args.vmlinux:
        vmlinux = args.vmlinux
    else:
        parser.error("one of --release-dir or --vmlinux is required")

    try:
        if not os.path.exists(vmlinux):
            raise ValueError("vmlinux not found: %s" % vmlinux)
        if args.config and not os.path.exists(args.config):
            raise ValueError("config not found: %s" % args.config)

        elf = Elf(vmlinux)
        baseline_elf = None
        baseline_mode = None
        try:
            if args.baseline:
                base_path = args.baseline
                if os.path.isdir(base_path):
                    base_path = os.path.join(base_path, "vmlinux.elf")
                if not os.path.exists(base_path):
                    raise ValueError("baseline not found: %s" % base_path)
                baseline_elf = Elf(base_path)
                baseline_mode = mem_alloc_mode(find_config(
                    os.path.dirname(os.path.abspath(base_path)),
                    base_path))

            banner_release = find_release(elf)
            if args.release:
                release = args.release
                release_source = "user"
            elif banner_release:
                release = banner_release
                release_source = "banner"
            else:
                base = release_dir or os.path.dirname(os.path.abspath(vmlinux))
                release = os.path.basename(base.rstrip("/")) or "unknown"
                release_source = "directory"

            config_path = args.config or find_config(release_dir, vmlinux)
            mode = mem_alloc_mode(config_path)
            if baseline_mode is None and baseline_elf is not None:
                baseline_mode = mode
            fields = collect(elf, baseline_elf, mode, baseline_mode,
                             config_path)
            layout, layout_fields, layout_defaulted = layout_from_args(args)
            fields.extend(layout_fields)
            if args.release and banner_release and \
                    args.release != banner_release:
                fields.append({
                    "name": "banner_release",
                    "value": banner_release,
                    "status": "INFO",
                    "evidence": "--release override differs from banner",
                })
            snippet = build_snippet(release, fields, args.label, layout,
                                    layout_defaulted)
            diff = symbol_diff(elf, baseline_elf)
            kosyms = None
            ko_error = None
            if args.ko:
                try:
                    kosyms = generate_ko_syms(elf.symbols, args.ko)
                except (ValueError, OSError, ELFError) as exc:
                    ko_error = str(exc)
            report = {
                "cve": CVE,
                "release": release,
                "release_source": release_source,
                "banner_release": banner_release,
                "vmlinux": os.path.abspath(vmlinux),
                "config": os.path.abspath(config_path) if config_path else None,
                "fields": fields,
                "snippet": snippet,
                "label": args.label,
                "layout": layout,
                "layout_defaulted": layout_defaulted,
                "symbol_diff": diff,
                "ko": os.path.abspath(args.ko) if args.ko else None,
                "kosyms": None if kosyms is None else {
                    "patched": len(kosyms[0]),
                    "missing": len(kosyms[1]),
                    "missing_names": kosyms[1],
                },
                "ko_error": ko_error,
            }
            if args.json:
                print(json.dumps(report, indent=2))
            else:
                print_report(release, release_source, vmlinux, fields, snippet,
                             diff, kosyms, ko_error, args.out)
            if args.out:
                write_outputs(args.out, report, kosyms)
            bad = [f for f in fields
                   if f["status"] in ("UNRESOLVED", "CHANGED")]
            if kosyms is not None and kosyms[1]:
                bad.append({"name": "ko-syms"})
            if ko_error:
                bad.append({"name": "ko"})
            return 2 if bad else 0
        finally:
            if baseline_elf is not None:
                baseline_elf.close()
            elf.close()
    except (OSError, ValueError, ELFError) as exc:
        print("error: %s" % exc, file=sys.stderr)
        return 3


if __name__ == "__main__":
    sys.exit(main())
