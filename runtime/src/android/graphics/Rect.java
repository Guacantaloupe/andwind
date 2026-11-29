package android.graphics;

public class Rect {
    public int left, top, right, bottom;
    public Rect() {}
    public Rect(int left, int top, int right, int bottom) { this.left=left; this.top=top; this.right=right; this.bottom=bottom; }
    public int width() { return right - left; }
    public int height() { return bottom - top; }
    public boolean contains(int x, int y) { return x >= left && x < right && y >= top && y < bottom; }
    public void set(int l, int t, int r, int b) { left=l; top=t; right=r; bottom=b; }
    public void set(Rect r) { set(r.left, r.top, r.right, r.bottom); }
    public boolean isEmpty() { return left >= right || top >= bottom; }
    public String toString() { return "Rect(" + left + "," + top + "," + right + "," + bottom + ")"; }
}
