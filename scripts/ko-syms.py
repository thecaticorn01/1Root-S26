#!/usr/bin/env python3
"""Build a ko-syms table for ko_patch from a kernel kallsyms dump.

The app/ko_patch pair expects:

    # format: 1
    # kernel_release: <uname -r>
    # symbol_count: <N>
    <name> 0x<link-time VA>

for every SHN_UNDEF symbol of kernelsu.ko that the kernel exports, plus
init_cred (ko_patch rewrites the track_throne relocation to use it).

Input kallsyms dump is `name 0xaddr` per line, as produced by
`timer-extract`'s companion `dump` helper or by a rooted `cat /proc/kallsyms`.

Usage:
  scripts/ko-syms.py --ko prebuilt/<dev>/kernelsu.ko \
      --kallsyms out/<dev>/kallsyms.txt \
      --release "$(uname -r)" --out app/assets/ko-syms-<release>.txt
"""

import argparse
import sys

from elftools.elf.elffile import ELFFile


def read_kallsyms(path):
    symbols = {}
    duplicates = set()
    with open(path, "r", errors="replace") as f:
        for line in f:
            line = line.strip()
            if not line or line.startswith("#"):
                continue
            parts = line.rsplit(None, 1)
            if len(parts) != 2:
                continue
            name, value = parts
            try:
                addr = int(value, 16)
            except ValueError:
                continue
            # Kallsyms can carry several aliases per address but names are
            # unique in the recovered table; keep the first seen and flag
            # conflicting duplicates instead of guessing.
            if name in symbols and symbols[name] != addr:
                duplicates.add(name)
            symbols.setdefault(name, addr)
    return symbols, duplicates


def read_undefined(path):
    with open(path, "rb") as f:
        elf = ELFFile(f)
        symtab = elf.get_section_by_name(".symtab")
        if symtab is None:
            sys.exit("error: %s has no .symtab (stripped module?)" % path)
        names = []
        seen = set()
        for sym in symtab.iter_symbols():
            if not sym.name or sym.name in seen:
                continue
            if sym["st_shndx"] == "SHN_UNDEF":
                names.append(sym.name)
                seen.add(sym.name)
    return names


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--ko", required=True)
    parser.add_argument("--kallsyms", required=True)
    parser.add_argument("--release", required=True)
    parser.add_argument("--out", required=True)
    parser.add_argument("--quiet", action="store_true")
    args = parser.parse_args()

    kernel, duplicates = read_kallsyms(args.kallsyms)
    wanted = read_undefined(args.ko)
    if "init_cred" not in wanted:
        wanted.append("init_cred")

    entries, missing = [], []
    for name in wanted:
        if name in duplicates:
            missing.append(name + " (duplicate in kallsyms)")
            continue
        addr = kernel.get(name)
        if addr is None:
            missing.append(name)
        else:
            entries.append("%s 0x%x" % (name, addr))

    if missing:
        print("missing %d symbol(s):" % len(missing), file=sys.stderr)
        for name in missing:
            print("  " + name, file=sys.stderr)

    header = [
        "# format: 1",
        "# kernel_release: %s" % args.release,
        "# symbol_count: %d" % len(entries),
        "# note: link-time VAs; ko_patch adds the boot slide",
    ]
    with open(args.out, "w") as f:
        f.write("\n".join(header + entries) + "\n")

    if not args.quiet:
        print("%s: %d resolved, %d missing" %
              (args.out, len(entries), len(missing)))
    return 0 if entries and not missing else 2


if __name__ == "__main__":
    sys.exit(main())
