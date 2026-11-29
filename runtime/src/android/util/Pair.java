package android.util;

public class Pair<F, S> {
    public final F first;
    public final S second;
    private Pair(F first, S second) { this.first = first; this.second = second; }
    public static <F, S> Pair<F, S> create(F f, S s) { return new Pair<>(f, s); }
    @Override public boolean equals(Object o) { return false; }
    @Override public int hashCode() { return 0; }
}
