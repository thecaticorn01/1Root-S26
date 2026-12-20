#!/system/bin/sh
# CVE-2026-98260 app entry, executed as shell (uid 2000) through Shizuku.
# KernelSU adaptation follows the MagicRoot YLP-W00 flow: extract ksud and the
# KMI kernelsu.ko from the installed manager, patch the module for this boot,
# load it with allow_shell=1 from the CAP_SYS_MODULE process, grant root, and
# install ksud.
set -u
D=$(cd "$(dirname "$0")" && pwd)
# The exec'd CAP_SYS_MODULE child may not be the owner of this directory and
# may lack CAP_DAC_OVERRIDE; keep the work directory traversable for it.
chmod 755 "$D" 2>/dev/null || true

# Exploit dispatcher: 98260 (default) or 99491 (Wacom HID UAF).
if [ "${CVE_EXPLOIT_MODE:-98260}" = "99491" ]; then
    exec sh "$D/run_99491.sh" "$@"
fi

BOOT_ID=$(cat /proc/sys/kernel/random/boot_id)
[ -n "$BOOT_ID" ] || BOOT_ID=unknown
PARKED="$D/PARKED"

# A parked launcher holds a stale timer zombie.  Reaping it panics the kernel,
# so a new run in the same boot must be refused.  After a real reboot the
# marker is stale and can be removed.
if [ -f "$PARKED" ]; then
    if [ "$(cat "$PARKED")" = "$BOOT_ID" ]; then
        echo "FAIL=parked_zombie (same boot has a held stale timer; reboot is required)"
        exit 1
    fi
    rm -f "$PARKED"
fi

SO="${1:-}"
if [ -f "$D/libmagicroot.so" ]; then
    SO="$D/libmagicroot.so"
fi
if [ -z "$SO" ] || [ ! -f "$SO" ]; then
    echo "FAIL=missing_native_lib"
    exit 1
fi
chmod 755 "$D/magicroot"
if [ ! -x "$D/magicroot" ]; then
    echo "FAIL=missing_launcher"
    exit 1
fi

export CVE_SO="$SO"
export CVE_ROOT_SCRIPT="$D/root_stage.sh"
echo "CVE-2026-98260 uid=$(id -u) selinux=$(getenforce) so=$SO"

# A module loaded by df.root/another path.  If its userspace is already
# installed, reuse it; if shell su is unavailable, try the GRANT_ROOT
# bootstrap once.  It must have been loaded with allow_shell=1 for uid 2000
# to pass the allowlist check.
if grep -q '^kernelsu ' /proc/modules; then
    echo "[ksu] module already live; probe existing userspace"
    if ! "$D/magicroot" --check; then
        echo "FAIL=precheck"
        exit 1
    fi
    OUT=$(su -c id 2>&1)
    rc=$?
    echo "$OUT"
    if [ "$rc" -eq 0 ] && echo "$OUT" | grep -q 'u:r:ksu:s0'; then
        echo DONE
        exit 0
    fi
    echo "[ksu] shell su unavailable; trying GRANT_ROOT bootstrap"
    if "$D/magicroot" ksugrant; then
        OUT=$(su -c id 2>&1)
        rc=$?
        echo "$OUT"
        if [ "$rc" -eq 0 ] && echo "$OUT" | grep -q 'u:r:ksu:s0'; then
            echo DONE
            exit 0
        fi
    fi
    echo "FAIL=su_unavailable (GRANT_ROOT bootstrap failed; module may lack"
    echo " allow_shell=1, or /data/adb/ksud is missing)"
    exit 1
fi

# Find the installed KernelSU manager and cache ksud/kernelsu.ko per manager
# version + running release under $D/cache.  Only shell-level access to the
# manager's lib/arm64/libksud.so is needed.  CVE_KSU_MANAGER is the App's
# persisted picker choice; without it, probe the known forks.
MGR=""
MANAGER_LIB=""
APK=""

try_manager() {
    p=$1
    [ -n "$p" ] || return 1
    case "${CVE_KSU_MANAGER_LIB:-}" in
        */"$p"-*/lib/*)
            if [ -r "$CVE_KSU_MANAGER_LIB" ]; then
                MANAGER_LIB=$CVE_KSU_MANAGER_LIB
                APK=${CVE_KSU_MANAGER_LIB%/*/*/*}/base.apk
                MGR=$p
                return 0
            fi
            ;;
    esac
    a=$(pm path "$p" 2>&1 | sed -n 's/^package://p' | head -1)
    [ -n "$a" ] || return 1
    lib=${a%/*}/lib/arm64/libksud.so
    [ -r "$lib" ] || lib=${a%/*}/lib/arm64-v8a/libksud.so
    [ -r "$lib" ] || return 1
    MGR=$p
    APK=$a
    MANAGER_LIB=$lib
    return 0
}

if [ -n "${CVE_KSU_MANAGER:-}" ]; then
    if ! try_manager "$CVE_KSU_MANAGER"; then
        echo "FAIL=selected_manager_unusable ($CVE_KSU_MANAGER)"
        exit 1
    fi
    echo "[ksu] using selected manager=$MGR"
else
    for p in me.weishu.kernelsu com.derq31.kernelsu com.rifsxd.ksunext \
             com.kowx712.kernelsu com.sukisu.ultra com.resukisu.resukisu \
             com.king.kernelsu com.dark.ksu.manager; do
        try_manager "$p" && break
    done
fi
if [ -z "$MGR" ]; then
    echo "FAIL=no_su_manager"
    exit 1
fi
KREL=$(uname -r)
KMI_ANDROID=$(printf '%s' "$KREL" | sed -n 's/.*-android\([0-9][0-9]*\).*/\1/p')
KMI_MM=$(printf '%s' "$KREL" | cut -d. -f1-2)
if [ -z "$KMI_ANDROID" ]; then
    echo "FAIL=bad_kmi"
    exit 1
fi
KMI="android${KMI_ANDROID}-${KMI_MM}"
BUNDLED_KO="$D/ksu-ko/${KMI}_kernelsu.ko"
MGR_VER=$(dumpsys package "$MGR" 2>/dev/null | sed -n 's/.*versionName=//p' | head -1)
[ -n "$MGR_VER" ] || MGR_VER=unknown
APK_STAMP=$(stat -c '%s-%Y' "$APK" 2>/dev/null || echo unknown)
CACHE="$D/cache"
CACHE_KEY="${MGR}|${MGR_VER}|${APK_STAMP}|${KREL}|${KMI}"
mkdir -p "$CACHE" 2>/dev/null

# Prefer bundled aarch64 KSU LKM (offline/fixed source); fall back to manager extraction.
if [ -s "$BUNDLED_KO" ]; then
    cp -f "$BUNDLED_KO" "$D/kernelsu.ko" || { echo "FAIL=stage_bundled_ko"; exit 1; }
    echo "[ksu] ko source=bundled kmi=$KMI file=$(basename "$BUNDLED_KO")"
    if [ -f "$CACHE/key" ] && [ "$(cat "$CACHE/key" 2>/dev/null)" = "$CACHE_KEY" ] \
       && [ -x "$CACHE/ksud" ]; then
        echo "[ksu] cache hit (ksud) manager=$MGR ver=$MGR_VER kmi=$KMI"
        cp -f "$CACHE/ksud" "$D/ksud" || { echo "FAIL=stage_ksud"; exit 1; }
        chmod 755 "$D/ksud"
    else
        echo "[ksu] extracting ksud from installed manager"
        cp -f "$MANAGER_LIB" "$D/ksud" || { echo "FAIL=stage_ksud"; exit 1; }
        chmod 755 "$D/ksud"
        if cp -f "$D/ksud" "$CACHE/ksud.tmp" &&
           chmod 755 "$CACHE/ksud.tmp" &&
           mv -f "$CACHE/ksud.tmp" "$CACHE/ksud" &&
           printf '%s\n' "$CACHE_KEY" > "$CACHE/key.tmp" &&
           mv -f "$CACHE/key.tmp" "$CACHE/key"; then
            echo "[ksu] cache stored (ksud) manager=$MGR ver=$MGR_VER kmi=$KMI"
        else
            rm -f "$CACHE/ksud.tmp" "$CACHE/key.tmp"
            echo "[ksu] cache store skipped"
        fi
    fi
elif [ -f "$CACHE/key" ] && [ "$(cat "$CACHE/key" 2>/dev/null)" = "$CACHE_KEY" ] \
   && [ -s "$CACHE/kernelsu.ko" ] && [ -x "$CACHE/ksud" ]; then
    echo "[ksu] cache hit manager=$MGR ver=$MGR_VER kmi=$KMI"
    cp -f "$CACHE/ksud" "$D/ksud" || { echo "FAIL=stage_ksud"; exit 1; }
    cp -f "$CACHE/kernelsu.ko" "$D/kernelsu.ko" || { echo "FAIL=stage_ko"; exit 1; }
    chmod 755 "$D/ksud"
else
    echo "[ksu] no bundled ko for kmi=$KMI; extracting ksud/kernelsu.ko from installed manager"
    cp -f "$MANAGER_LIB" "$D/ksud" || { echo "FAIL=stage_ksud"; exit 1; }
    chmod 755 "$D/ksud"
    "$D/ksud" debug extract-binary "${KMI}_kernelsu.ko" "$D/kernelsu.ko" \
        >"$D/extract.log" 2>&1
    if [ ! -s "$D/kernelsu.ko" ]; then
        echo "FAIL=extract_ko"
        tail -5 "$D/extract.log"
        exit 1
    fi
    # Publish the cache atomically: data first, key last.
    if cp -f "$D/ksud" "$CACHE/ksud.tmp" &&
       chmod 755 "$CACHE/ksud.tmp" &&
       mv -f "$CACHE/ksud.tmp" "$CACHE/ksud" &&
       cp -f "$D/kernelsu.ko" "$CACHE/kernelsu.ko.tmp" &&
       mv -f "$CACHE/kernelsu.ko.tmp" "$CACHE/kernelsu.ko" &&
       printf '%s\n' "$CACHE_KEY" > "$CACHE/key.tmp" &&
       mv -f "$CACHE/key.tmp" "$CACHE/key"; then
        echo "[ksu] cache stored manager=$MGR ver=$MGR_VER kmi=$KMI"
    else
        rm -f "$CACHE/ksud.tmp" "$CACHE/kernelsu.ko.tmp" "$CACHE/key.tmp"
        echo "[ksu] cache store skipped"
    fi
fi
echo "[ksu] manager=$MGR ko=$(ls -l "$D/kernelsu.ko" | awk '{print $5}')B kmi=$KMI ko_source=$([ -s "$BUNDLED_KO" ] && echo bundled || echo manager/cache)"
# major.minor.patch fallback.  ko_patch additionally validates the header
# against $KREL, so a stale or wrong-build table fails closed.
KVER=$(uname -v 2>/dev/null || echo unknown)
KVER_SAFE=$(echo "$KVER" | tr -cs 'A-Za-z0-9._-' '_' | sed 's/^_//;s/_$//')
SYMS_SPECIFIC="ko-syms-${KREL}__${KVER_SAFE}.txt"
SYMS="ko-syms-${KREL}.txt"
if [ -r "$D/$SYMS_SPECIFIC" ]; then
    SYMS="$SYMS_SPECIFIC"
fi
if [ ! -r "$D/$SYMS" ]; then
    echo "FAIL=missing_ko_syms ($SYMS)"
    exit 1
fi
echo "[ksu] syms=$SYMS"
export CVE_KSU_MANAGER_APPID="${CVE_KSU_MANAGER_APPID:-}"
echo "[ksu] manager_appid=${CVE_KSU_MANAGER_APPID:-unset}"
export CVE_KSU_MODE=1
export CVE_KSU_KO="$D/kernelsu.ko"
export CVE_KSU_PATCHED="$D/ksu-patched.ko"
export CVE_KSU_SYMS="$D/$SYMS"
export CVE_KREL="$KREL"
export CVE_KSUD="$D/ksud"
export CVE_PARKED_FILE="$PARKED"

# The patched image is regenerated for this boot.  Never let a stale file
# from a previous boot's slide survive to be opened by finit_module().
rm -f "$D/ksu-patched.ko"

# root_stage.sh runs as uid 0 and consumes this marker; the plugin list lives
# under /data/adb/modules, which this shell cannot write.
if [ "${CVE_KSU_DISABLE_MODULES:-0}" = "1" ]; then
    : > "$D/disable_modules" || true
else
    rm -f "$D/disable_modules"
fi

# Run the launcher in the background with stdout/stderr in a regular file.
# Do not use a pipeline: the shell would wait for the keeper even after the
# reader stops at KSU_CHAIN_OK, and a worker that parks on a held zombie would
# make the App job hang.  Poll the log instead; the launcher has its own
# session (lifecycle.h), so it survives run.sh exiting.
LOG="$D/run.log"
: > "$LOG"
"$D/magicroot" > "$LOG" 2>&1 &
launcher_pid=$!
ok=0
held=0
seen=0
while :; do
    total=$(wc -l < "$LOG")
    [ -n "$total" ] || total=0
    if [ "$total" -gt "$seen" ]; then
        tail -n +$((seen + 1)) "$LOG" | head -n $((total - seen))
        seen=$total
    fi
    if grep -q '^KSU_CHAIN_HELD$' "$LOG"; then
        held=1
    fi
    if grep -q '^KSU_CHAIN_OK$' "$LOG"; then
        ok=1
        break
    fi
    if grep -q '^KSU_CHAIN_FAIL$' "$LOG"; then
        ok=2
        break
    fi
    if ! kill -0 "$launcher_pid" 2>/dev/null; then
        # One final read after the launcher disappeared, then classify.
        total=$(wc -l < "$LOG")
        [ -n "$total" ] || total=0
        if [ "$total" -gt "$seen" ]; then
            tail -n +$((seen + 1)) "$LOG" | head -n $((total - seen))
            seen=$total
        fi
        break
    fi
    sleep 1
done

if [ "$held" = 1 ]; then
    printf '%s\n' "$BOOT_ID" > "$PARKED" || true
    echo "PARKED=1"
fi
# The keeper writes the same marker if the worker died before emitting a
# status line; surface it to the App even when the poll saw no HELD line.
if [ -f "$PARKED" ] && [ "$(cat "$PARKED")" = "$BOOT_ID" ]; then
    echo "PARKED=1"
fi
if [ "$ok" = 1 ]; then
    echo DONE
    exit 0
fi
if [ "$ok" = 2 ]; then
    echo "FAIL=ksu_chain"
    exit 1
fi
echo "FAIL=launcher_exited"
exit 1
