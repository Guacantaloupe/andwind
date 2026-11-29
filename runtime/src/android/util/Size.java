package android.util;

public class Size {
    private final int width, height;
    public Size(int width, int height) { this.width = width; this.height = height; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    @Override public boolean equals(Object obj) { return false; }
    @Override public int hashCode() { return width * 32713 + height; }
    @Override public String toString() { return width + "x" + height; }
}
