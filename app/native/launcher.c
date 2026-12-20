/*
 * Launcher for the app's native library.
 *
 * The Android app cannot run the exploit in its own (untrusted_app) domain:
 * the tracefs leaks require the shell uid.  The UI therefore deploys this
 * launcher plus libmagicroot.so to /data/local/tmp and runs the launcher
 * through Shizuku, i.e. as uid 2000.
 *
 * The launcher only dlopens the library and dispatches:
 *   argv[0] == ""          -> the execing timer thread (exit quietly)
 *   argv[1] == "wait"      -> cve98260_wait(), the exec'd cred child
 *   otherwise              -> cve98260_main(), the exploit
 *
 * KernelSU mode is special: the re-exec'd child has freshly planted root
 * creds, and on some builds the dynamic linker refuses to map a library for
 * that credential state.  The launcher therefore implements the two-second
 * wait/finit handshake itself for CVE_KSU_MODE=1, so a module load never
 * depends on dlopen.  The normal shell path still goes through the library.
 */
#define _GNU_SOURCE
#include <dlfcn.h>
#include <errno.h>
#include <stdarg.h>
#include <time.h>
#include <fcntl.h>
#include <limits.h>
#include <signal.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/auxv.h>
#include <sys/mman.h>
#include <sys/stat.h>
#include <sys/syscall.h>
#include <unistd.h>

#include "ksu_child.h"

static const char *lib_path(void)
{
    static char buf[PATH_MAX];
    const char *env = getenv("CVE_SO");
    ssize_t n;

    if (env && *env && access(env, R_OK) == 0)
        return env;
    n = readlink("/proc/self/exe", buf, sizeof(buf) - 1);
    if (n <= 0)
        return "./libmagicroot.so";
    buf[n] = 0;
    char *slash = strrchr(buf, '/');
    if (!slash)
        return "./libmagicroot.so";
    strcpy(slash + 1, "libmagicroot.so");
    return buf;
}

static unsigned long long status_hex(const char *key)
{
    char line[256], prefix[32];
    unsigned long long value = 0;
    FILE *f = fopen("/proc/self/status", "r");

    if (!f)
        return 0;
    snprintf(prefix, sizeof(prefix), "%s:", key);
    while (fgets(line, sizeof(line), f))
        if (!strncmp(line, prefix, strlen(prefix)) &&
            sscanf(line + strlen(prefix), "%llx", &value) == 1)
            break;
    fclose(f);
    return value;
}

static const char *self_context(void)
{
    static char buf[128];
    int fd = open("/proc/self/attr/current", O_RDONLY);
    ssize_t n;

    if (fd < 0)
        return "?";
    n = read(fd, buf, sizeof(buf) - 1);
    close(fd);
    if (n <= 0)
        return "?";
    buf[n] = 0;
    buf[strcspn(buf, "\r\n")] = 0;
    return buf;
}

static void child_identity(const char *tag)
{
    printf("[child] %s uid=%d euid=%d secure=%lu CapEff=%#llx "
           "NoNewPrivs=%d ctx=%s so=%s\n",
           tag, (int)syscall(SYS_getuid), (int)syscall(SYS_geteuid),
           getauxval(AT_SECURE), status_hex("CapEff"),
           (int)status_hex("NoNewPrivs"), self_context(), lib_path());
    fflush(stdout);
}

/*
 * A rejected module is explained only in the kernel log.  The child is the
 * only process in the chain that still has CAP_SYSLOG after the cred plant,
 * so dump the tail of the ring buffer here, before parking the boot.
 */
static void dump_kmsg_tail(void)
{
    static char buf[32768];
    long n;
    int e;

    errno = 0;
    n = syscall(SYS_syslog, 3 /* SYSLOG_ACTION_READ_ALL */, buf,
                sizeof(buf) - 1);
    e = errno;
    if (n <= 0) {
        printf("[child] kmsg dump unavailable n=%ld errno=%d\n", n, e);
        fflush(stdout);
        return;
    }
    buf[n] = 0;
    printf("[child] --- kmsg tail (%ld bytes) ---\n", n);
    fwrite(buf, 1, (size_t)n, stdout);
    printf("[child] --- end kmsg ---\n");
    fflush(stdout);
}

/*
 * KernelSU child: report readiness on fd 4, wait for the parent's go byte on
 * fd 3, then load the already-patched module.  Mirrors wait_child_main() in
 * cve98260.c; keep ksu_child.h in sync with struct child_report.
 *
 * Since 1.5.4 the exec thread opens the patched module before execve() and
 * exports the descriptor as CVE_KSU_FD.  Prefer that descriptor: it was
 * opened with the pre-plant shell creds, so the child never performs an
 * open() that Defex can reject for the new root creds.  Fall back to a local
 * open for the non-evict path, which does not pass a descriptor.  Since
 * 1.5.5 the module is patched before the exec thread is released, so the
 * descriptor and the memfd both hold the current boot's image.
 */
/*
 * The child's stdout writes are lost when the kernel dies inside a loader
 * call: they are still in the page cache when the phone reboots.  The exec
 * thread hands us an O_APPEND descriptor opened before the cred plant, so
 * every breadcrumb can be fsync()'d and survives a panic.
 */
static int g_clog = -1;

static long child_clock_ms(void)
{
    struct timespec ts = {0, 0};

    clock_gettime(CLOCK_MONOTONIC, &ts);
    return (long)ts.tv_sec * 1000L + ts.tv_nsec / 1000000L;
}

static void ctrace(const char *fmt, ...)
{
    char b[1024];
    va_list ap;
    int n;

    va_start(ap, fmt);
    n = vsnprintf(b, sizeof(b), fmt, ap);
    va_end(ap);
    if (n <= 0)
        return;
    /*
     * fd 4 is the status pipe: it is the one descriptor this child has
     * already proven it can write after the cred plant.  Regular-file writes
     * (stdout and child.log) failed silently in 1.5.8, so send a framed line
     * to the parent as well; the parent fsyncs each one into run.log.
     */
    {
        char frame[1200];
        int len = snprintf(frame + 1, sizeof(frame) - 2, "%ldms %s",
                           child_clock_ms(), b);

        if (len > 0 && (size_t)len + 2 <= sizeof(frame)) {
            frame[0] = '!';
            frame[(size_t)len + 1] = '\n';
            (void)write(4, frame, (size_t)len + 2);
        }
    }
    printf("[child %ldms] %s\n", child_clock_ms(), b);
    fflush(stdout);
    if (g_clog >= 0) {
        char line[1200];
        int len = snprintf(line, sizeof(line), "[child %ldms] %s\n",
                           child_clock_ms(), b);

        if (len > 0) {
            ssize_t w = write(g_clog, line, (size_t)len);

            (void)w;
            fsync(g_clog);
        }
    }
}

static int ksu_wait(void)
{
    struct child_report rep;
    const char *ko = getenv("CVE_KSU_PATCHED");
    const char *fd_env = getenv("CVE_KSU_FD");
    const char *mf_env = getenv("CVE_KSU_MEMFD");
    struct stat stb;
    void *mbuf = NULL;
    unsigned long long msize = 0;
    int mfd = -1;
    void *sbuf = NULL;
    unsigned long long ssize = 0;
    int sfd = -1;
    const char *log_env = getenv("CVE_KSU_LOG_FD");
    const char *stock_env = getenv("CVE_KSU_STOCK_MEMFD");
    char ch;
    int hello = CHILD_HELLO;
    int fd = -1, fe = 0, pe = 0, ine = 0;
    long rc = -1, sf, sfg;
    int sfe, sfge;

    if (log_env && *log_env) {
        int x = atoi(log_env);

        if (x >= 3)
            g_clog = x;
    }
    (void)signal(SIGPIPE, SIG_IGN);
    child_identity("pre-hello");
    /* Hello must be first: the parent reads exactly one int from this pipe. */
    if (write(4, &hello, sizeof(hello)) != sizeof(hello)) {
        ctrace("hello write failed errno=%d", errno);
        _exit(130);
    }
    ctrace("enter pid=%d log=%d", (int)getpid(), g_clog);
    ctrace("hello sent; waiting for go");
    if (read(3, &ch, 1) != 1) {
        ctrace("go read failed errno=%d", errno);
        _exit(131);
    }
    ctrace("go received");
    close(3);

    memset(&rep, 0, sizeof(rep));
    rep.magic = CHILD_MAGIC;
    rep.ksu_ret = -1;
    rep.ko_fd = -1;
    rep.ko_memfd = -1;
    rep.stage = CHILD_STAGE_NONE;

    /*
     * Map the module image the parent copied into a memfd.  It was created
     * before the victim fork, so it carries the pre-plant creds as well and
     * can be loaded with init_module() if finit_module() is denied.
     */
    if (mf_env && *mf_env) {
        int x = atoi(mf_env);

        if (x >= 0) {
            errno = 0;
            if (fstat(x, &stb) == 0 && S_ISREG(stb.st_mode) &&
                stb.st_size > 0) {
                void *p = mmap(NULL, (size_t)stb.st_size, PROT_READ,
                               MAP_PRIVATE, x, 0);

                if (p != MAP_FAILED) {
                    mbuf = p;
                    msize = (unsigned long long)stb.st_size;
                    mfd = x;
                } else {
                    ctrace("memfd=%d mmap errno=%d", x, errno);
                }
            } else {
                ctrace("memfd=%d fstat errno=%d", x, errno);
            }
        }
    }
    rep.ko_memfd = mfd;
    rep.ko_memfd_size = msize;

    /* Unpatched manager image, captured pre-plant for the control probe. */
    if (stock_env && *stock_env) {
        int x = atoi(stock_env);

        if (x >= 0) {
            errno = 0;
            if (fstat(x, &stb) == 0 && S_ISREG(stb.st_mode) &&
                stb.st_size > 0) {
                void *p = mmap(NULL, (size_t)stb.st_size, PROT_READ,
                               MAP_PRIVATE, x, 0);

                if (p != MAP_FAILED) {
                    sbuf = p;
                    ssize = (unsigned long long)stb.st_size;
                    sfd = x;
                    ctrace("stock memfd=%d image=%llu bytes", sfd, ssize);
                } else {
                    ctrace("stock memfd=%d mmap errno=%d", x, errno);
                }
            } else {
                ctrace("stock memfd=%d fstat errno=%d", x, errno);
            }
        }
    }

    /*
     * Prefer the inherited descriptor.  Validate it with fstat() and a
     * short pread(): a rejection here is a read-side LSM deny, which is
     * different from a failed finit_module() and must be visible in the
     * report.
     */
    if (fd_env && *fd_env) {
        int x = atoi(fd_env);

        if (x >= 0) {
            errno = 0;
            if (fstat(x, &stb) == 0 && S_ISREG(stb.st_mode)) {
                char probe[16];

                fd = x;
                rep.stage = CHILD_STAGE_FD;
                rep.ko_size = (unsigned long long)stb.st_size;
                rep.ko_mode = (int)stb.st_mode;
                errno = 0;
                if (pread(fd, probe, sizeof(probe), 0) < 0) {
                    pe = errno;
                    rep.probe_errno = pe;
                    ctrace("inherited fd=%d pread errno=%d", fd, pe);
                }
            } else {
                ine = errno;
                ctrace("inherited fd=%d fstat errno=%d", x, ine);
                if (x > 4)
                    close(x);
            }
        }
    }
    if (fd < 0) {
        rep.open_errno = ine;
        if (!ko || !*ko) {
            rep.ksu_ret = -2;
            ctrace("CVE_KSU_PATCHED missing");
        } else {
            errno = 0;
            fd = open(ko, O_RDONLY | O_CLOEXEC);
            if (fd < 0) {
                fe = errno;
                rep.open_errno = fe;
                ctrace("open %s failed errno=%d", ko, fe);
            } else {
                rep.stage = CHILD_STAGE_OPEN;
            }
        }
    }

    if (fd >= 0 || mbuf) {
        if (fd >= 0) {
            if (fstat(fd, &stb) == 0) {
                rep.ko_size = (unsigned long long)stb.st_size;
                rep.ko_mode = (int)stb.st_mode;
            }
            rep.ko_fd = fd;
        }
        errno = 0;
        sf = syscall(SYS_setfsuid, 0);
        sfe = errno;
        errno = 0;
        sfg = syscall(SYS_setfsgid, 0);
        sfge = errno;
        ctrace("setfsuid/setfsgid 0: prev=%ld/%ld errno=%d/%d",
              sf, sfg, sfe, sfge);
    }
    child_identity("pre-finit");

    rep.uid = (int)syscall(SYS_getuid);
    rep.euid = (int)syscall(SYS_geteuid);
    rep.cap_effective = status_hex("CapEff");

    ctrace("pre-loader fd=%d memfd=%d/%llu uid=%d euid=%d CapEff=%#llx",
          fd, mfd, msize, rep.uid, rep.euid, rep.cap_effective);

    /*
     * Try the anonymous memfd image first.  finit_module() reads a
     * path-backed file descriptor and goes through the file hooks that the
     * first 1.5.6 runs never returned from; init_module() copies the image
     * from this userspace mapping and reaches only the module loader.
     */
    /*
     * Control probe: the unpatched manager module was captured with the
     * pre-plant creds.  It should fail cleanly (vermagic/CRC/signature) or,
     * if this kernel accepts it, succeed.  If this call takes the kernel
     * down, the fault is the loader/security path, not our patch.
     */
    if (sbuf) {
        long srr;
        int serr;

        ctrace("stock init_module start size=%llu", ssize);
        errno = 0;
        srr = syscall(SYS_init_module, sbuf, (unsigned long)ssize,
                      "allow_shell=1");
        serr = errno;
        ctrace("stock init_module(memfd=%d size=%llu)=%ld errno=%d",
              sfd, ssize, srr, serr);
        if (srr == 0) {
            rep.stage = CHILD_STAGE_INIT;
            rep.init_ret = (int)srr;
            rep.init_errno = serr;
            rep.ksu_ret = 0;
            rep.ksu_errno = 0;
        }
    }

    /*
     * Try the anonymous patched image next.  finit_module() reads a
     * path-backed file descriptor and goes through the file hooks that the
     * first 1.5.6 runs never returned from; init_module() copies the image
     * from this userspace mapping and reaches only the module loader.
     */
    if (mbuf && rep.ksu_ret != 0) {
        long irc;

        rep.stage = CHILD_STAGE_INIT;
        ctrace("init_module start size=%llu", msize);
        errno = 0;
        irc = syscall(SYS_init_module, mbuf, (unsigned long)msize,
                      "allow_shell=1");
        rep.init_ret = (int)irc;
        rep.init_errno = errno;
        ctrace("init_module(memfd=%d size=%llu)=%ld errno=%d",
              mfd, msize, irc, rep.init_errno);
        if (irc == 0) {
            rep.ksu_ret = 0;
            rep.ksu_errno = 0;
        }
    }

    /*
     * Fall back to the inherited path descriptor only when no memory-buffer
     * load succeeded.  A successful init_module() makes this unreachable.
     */
    if (rep.ksu_ret != 0 && fd >= 0) {
        rep.stage = CHILD_STAGE_FINIT;
        errno = 0;
        ctrace("finit_module start fd=%d", fd);
        rc = syscall(SYS_finit_module, fd, "allow_shell=1", 0);
        fe = errno;
        rep.ksu_ret = (int)rc;
        rep.ksu_errno = fe;
        ctrace("finit_module(fd=%d %s)=%ld errno=%d",
              fd, ko ? ko : "?", rc, fe);
    }
    if (rep.ksu_ret != 0)
        dump_kmsg_tail();
    if (fd >= 0)
        close(fd);
    if (mbuf)
        munmap(mbuf, (size_t)msize);
    if (sbuf)
        munmap(sbuf, (size_t)ssize);
    fflush(stdout);
    ctrace("writing report stage=%d finit=%d/%d init=%d/%d",
          rep.stage, rep.ksu_ret, rep.ksu_errno, rep.init_ret,
          rep.init_errno);
    {
        ssize_t n;

        /* 'R' frames the binary report so crumbs can share this pipe. */
        (void)write(4, "R", 1);
        n = write(4, &rep, sizeof(rep));
        ctrace("report written n=%zd", n);
    }
    close(4);
    _exit(rep.ksu_ret == 0 ? 0 : 2);
}

int main(int argc, char **argv)
{
    void *h;
    int (*run_main)(int, char **);
    int (*run_wait)(int);
    const char *so;
    const char *ksu_mode;

    if (argc > 0 && argv[0] && argv[0][0] == '\0')
        return 42;

    /*
     * stdout is run.log (a regular file), so glibc would buffer the child's
     * step logs until the report and lose them if a loader call hangs.
     */
    setvbuf(stdout, NULL, _IONBF, 0);

    ksu_mode = getenv("CVE_KSU_MODE");
    if (argc > 1 && !strcmp(argv[1], "wait") && ksu_mode &&
        !strcmp(ksu_mode, "1"))
        return ksu_wait();

    so = lib_path();
    h = dlopen(so, RTLD_NOW | RTLD_GLOBAL);
    if (!h) {
        int e = errno;
        const char *err = dlerror();

        printf("dlopen %s failed: %s (errno=%d)\n", so,
               err ? err : "(no dlerror)", e);
        fflush(stdout);
        fprintf(stderr, "dlopen %s failed: %s\n", so,
                err ? err : "(no dlerror)");
        child_identity("dlopen-fail");
        return 90;
    }
    run_main = (int (*)(int, char **))dlsym(h, "cve98260_main");
    run_wait = (int (*)(int))dlsym(h, "cve98260_wait");

    if (argc > 1 && !strcmp(argv[1], "wait")) {
        if (!run_wait) {
            fprintf(stderr, "cve98260_wait missing\n");
            return 91;
        }
        return run_wait(argc > 2 && !strcmp(argv[2], "shell"));
    }
    if (!run_main) {
        fprintf(stderr, "cve98260_main missing\n");
        return 92;
    }
    return run_main(argc, argv);
}
