// REVIA © 2026 reikop — https://github.com/reikop/revia
// PolyForm Strict License 1.0.0 and ADDITIONAL_PERMISSION.md: see LICENSE / ADDITIONAL_PERMISSION.md.
// Minimal setuid-root command helper for REVIA's Korean LG firmware images.
// Usage: reviasu -c "command" | reviasu /path/script.sh | reviasu command [args...]
// No libc: direct ARM Linux syscalls so an old API17 bionic linker is not needed.
typedef unsigned long usize;
typedef long ssize;

static long sys3(long n, long a, long b, long c) {
    register long r7 __asm__("r7") = n;
    register long r0 __asm__("r0") = a;
    register long r1 __asm__("r1") = b;
    register long r2 __asm__("r2") = c;
    __asm__ volatile("svc #0" : "+r"(r0) : "r"(r1), "r"(r2), "r"(r7) : "memory");
    return r0;
}

static void out(int fd, const char *s) {
    usize n = 0;
    while (s[n]) n++;
    sys3(4, fd, (long)s, (long)n);
}

static int same_prefix(const char *s, const char *p) {
    while (*p) if (*s++ != *p++) return 0;
    return 1;
}

static int streq(const char *a, const char *b) {
    while (*a && *a == *b) { a++; b++; }
    return *a == *b;
}

static void copy_str(char *d, const char *s, usize cap, usize *pos) {
    while (*s && *pos + 1 < cap) d[(*pos)++] = *s++;
}

static const char *const SAFE_ENV[] = {
    "PATH=/sbin:/vendor/bin:/system/sbin:/system/bin:/system/xbin",
    "LD_LIBRARY_PATH=/vendor/lib:/system/lib",
    "ANDROID_ROOT=/system",
    "ANDROID_DATA=/data",
    "HOME=/data/local/tmp",
    "TMPDIR=/data/local/tmp",
    "USER=root",
    "LOGNAME=root",
    0
};

static int kept_env(const char *e) {
    static const char *const skip[] = {
        "PATH=", "LD_LIBRARY_PATH=", "LD_PRELOAD=", "HOME=", "TMPDIR=",
        "USER=", "LOGNAME=", 0
    };
    for (int i = 0; skip[i]; i++) if (same_prefix(e, skip[i])) return 0;
    return 1;
}

static void fail(const char *msg) {
    out(2, "reviasu: ");
    out(2, msg);
    out(2, "\n");
    sys3(1, 127, 0, 0);
    for (;;) {}
}

int c_main(long argc, char **argv, char **envp) {
    // Ensure all three IDs are root when the setuid bit was honored.
    sys3(206, 0, 0, 0);              // setgroups32(0, NULL)
    if (sys3(210, 0, 0, 0) != 0) fail("not setuid root");
    if (sys3(208, 0, 0, 0) != 0) fail("not setuid root");

    static char *env[192];
    int en = 0;
    if (envp) {
        for (int i = 0; envp[i] && en < 176; i++)
            if (kept_env(envp[i])) env[en++] = envp[i];
    }
    for (int i = 0; SAFE_ENV[i] && en < 191; i++) env[en++] = (char *)SAFE_ENV[i];
    env[en] = 0;

    static char *shargv[128];
    int an = 0;
    shargv[an++] = (char *)"sh";
    if (argc == 1) {
        shargv[an] = 0;
    } else if (streq(argv[1], "-c") && argc >= 3) {
        shargv[an++] = (char *)"-c";
        shargv[an++] = argv[2];
        for (long i = 3; i < argc && an < 126; i++) shargv[an++] = argv[i];
        shargv[an] = 0;
    } else if (argv[1][0] == '/') {
        for (long i = 1; i < argc && an < 126; i++) shargv[an++] = argv[i];
        shargv[an] = 0;
    } else {
        static char cmd[8192];
        usize pos = 0;
        for (long i = 1; i < argc; i++) {
            if (i > 1) copy_str(cmd, " ", sizeof(cmd), &pos);
            copy_str(cmd, argv[i], sizeof(cmd), &pos);
        }
        if (pos == 0) fail("empty command");
        cmd[pos] = 0;
        shargv[an++] = (char *)"-c";
        shargv[an++] = cmd;
        shargv[an] = 0;
    }
    sys3(11, (long)"/system/bin/sh", (long)shargv, (long)env);
    fail("exec /system/bin/sh failed");
    return 127;
}

// Compiler may emit these for loops/copies with -O2.
void *memset(void *d, int c, usize n) {
    unsigned char *p = d;
    while (n--) *p++ = (unsigned char)c;
    return d;
}
void *memcpy(void *d, const void *s, usize n) {
    unsigned char *p = d; const unsigned char *q = s;
    while (n--) *p++ = *q++;
    return d;
}
