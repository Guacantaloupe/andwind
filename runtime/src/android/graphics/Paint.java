package android.graphics;

public class Paint {
    public enum Style { FILL, STROKE, FILL_AND_STROKE }
    public enum Cap { BUTT, ROUND, SQUARE }
    public enum Join { MITER, ROUND, BEVEL }
    public enum Align { LEFT, CENTER, RIGHT }
    private int color = 0xFF000000;
    private float textSize = 14;
    private boolean antiAlias = true;
    public Paint() {}
    public void setColor(int c) { color = c; }
    public int getColor() { return color; }
    public void setTextSize(float s) { textSize = s; }
    public float getTextSize() { return textSize; }
    public void setAntiAlias(boolean b) { antiAlias = b; }
    public boolean isAntiAlias() { return antiAlias; }
    public void setStyle(Style s) {}
    public float measureText(String text) { return text == null ? 0 : text.length() * textSize * 0.5f; }
    public void setAlpha(int a) { color = (color & 0x00FFFFFF) | ((a & 0xFF) << 24); }
    public int getAlpha() { return (color >>> 24) & 0xFF; }
}
