package android.text.method;

import android.text.Spannable;
import android.view.KeyEvent;
import android.view.MotionEvent;

public interface MovementMethod {
    boolean onKeyDown(android.widget.TextView widget, Spannable buffer, int keyCode, KeyEvent event);
    boolean onKeyUp(android.widget.TextView widget, Spannable buffer, int keyCode, KeyEvent event);
    boolean onKeyOther(android.widget.TextView widget, Spannable buffer, KeyEvent event);
    void onTakeFocus(android.widget.TextView widget, Spannable text, int direction);
    boolean onTrackballEvent(android.widget.TextView widget, Spannable text, MotionEvent event);
    boolean onTouchEvent(android.widget.TextView widget, Spannable text, MotionEvent event);
    boolean onGenericMotionEvent(android.widget.TextView widget, Spannable text, MotionEvent event);
    void initialize(android.widget.TextView widget, Spannable text);
    boolean canSelectArbitrarily();
}
