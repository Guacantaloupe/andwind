package android.graphics;

public final class Canvas {
    private final java.awt.Graphics2D g;
    private final float scale;

    public Canvas(java.awt.Graphics2D g, float scale) {
        this.g = g;
        this.scale = scale;
        g.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING,
                java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    public void fillRect(int x, int y, int w, int h, int color) {
        g.setColor(new java.awt.Color(color, true));
        g.fillRect(px(x), px(y), px(w), px(h));
    }

    public void drawText(String text, int x, int y, int color, float sizePx, boolean centered) {
        g.setColor(new java.awt.Color(color, true));
        g.setFont(g.getFont().deriveFont(sizePx * scale));
        java.awt.FontMetrics fm = g.getFontMetrics();
        int tx = px(x);
        int ty = px(y);
        if (centered) {
            tx -= fm.stringWidth(text) / 2;
        }
        g.drawString(text, tx, ty);
    }

    private int px(int v) {
        return Math.round(v * scale);
    }
}
