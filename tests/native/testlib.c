typedef unsigned long u64;
typedef long i64;

__attribute__((visibility("default")))
int add(int a, int b) {
    return a + b;
}

__attribute__((visibility("default")))
i64 sum_loop(i64 n) {
    i64 s = 0;
    for (i64 i = 1; i <= n; i++) {
        s += i * i;
    }
    return s;
}

static u64 table[4] = {11, 22, 33, 44};

__attribute__((visibility("default")))
u64 sum_table(void) {
    u64 s = 0;
    for (int i = 0; i < 4; i++) {
        s += table[i];
    }
    return s;
}

static const char msg[] = "native string ok";

__attribute__((visibility("default")))
const char *get_msg(void) {
    return msg;
}

__attribute__((visibility("default")))
u64 fib(u64 n) {
    if (n < 2) {
        return n;
    }
    return fib(n - 1) + fib(n - 2);
}

__attribute__((visibility("default")))
u64 many_args(u64 a1, u64 a2, u64 a3, u64 a4, u64 a5, u64 a6, u64 a7, u64 a8, u64 a9, u64 a10) {
    return a1 + a2 * 2 + a3 * 3 + a4 * 4 + a5 * 5 + a6 * 6 + a7 * 7 + a8 * 8 + a9 * 9 + a10 * 10;
}

__attribute__((visibility("default")))
u64 mul64(u64 a, u64 b) { return a * b; }

__attribute__((visibility("default")))
u64 umulh64(u64 a, u64 b) {
    __uint128_t r = (__uint128_t)a * b;
    return (u64)(r >> 64);
}

__attribute__((visibility("default")))
i64 shifts(i64 a, int s) {
    return (a >> s) ^ (a << (64 - s)) ^ (a >> 63);
}
