package andwind.ui;

import android.os.Looper;
import android.view.View;

import java.awt.Graphics2D;
import java.awt.Graphics;
import java.awt.RenderingHints;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public final class PlatformUI {
    public static final int DISPLAY_WIDTH = 480;
    public static final int DISPLAY_HEIGHT = 800;

    private static JFrame frame;
    private static JPanel panel;
    private static volatile View rootView;
    private static volatile boolean initialized;

    private PlatformUI() {}

    public static void init(String title) throws Exception {
        if (!java.awt.GraphicsEnvironment.isHeadless()) {
            SwingUtilities.invokeAndWait(() -> {
                frame = new JFrame(title);
                panel = new JPanel() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        super.paintComponent(g);
                        View root = rootView;
                        if (root == null) {
                            return;
                        }
                        Graphics2D g2 = (Graphics2D) g;
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
                        float scaleX = (float) getWidth() / DISPLAY_WIDTH;
                        float scaleY = (float) getHeight() / DISPLAY_HEIGHT;
                        android.graphics.Canvas canvas =
                                new android.graphics.Canvas(g2, Math.min(scaleX, scaleY));
                        root.draw(canvas);
                    }
                };
                frame.setContentPane(panel);
                frame.setSize(DISPLAY_WIDTH, DISPLAY_HEIGHT);
                frame.setLocationRelativeTo(null);
                frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                frame.setVisible(true);
            });
        } else {
            android.util.Log.w("Andwind", "无显示环境，跳过窗口创建（headless）");
        }
        initialized = true;
    }

    public static void setContentView(View view) {
        rootView = view;
        relayout();
        repaint();
    }

    public static void relayout() {
        View root = rootView;
        if (root != null) {
            root.layout(0, 0, DISPLAY_WIDTH, DISPLAY_HEIGHT);
        }
    }

    public static void repaint() {
        if (panel != null) {
            panel.repaint();
        }
    }

    public static boolean isInitialized() {
        return initialized;
    }

    public static void closeAll() {
        if (frame != null) {
            SwingUtilities.invokeLater(() -> frame.dispose());
        }
        Looper main = Looper.myLooper();
        if (main != null) {
            main.quit();
        }
    }
}
