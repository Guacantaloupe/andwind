package android.widget;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

public class EditText extends TextView {
    public EditText(Context context) { super(context); }
    public void setHint(CharSequence hint) {}
    public void setSelection(int index) {}
    public void setSelection(int start, int stop) {}
    public android.text.Editable getText() { return new android.text.SpannableStringBuilder(super.getText()); }
    public void setInputType(int type) {}
    public int getInputType() { return 0; }
    public void setImeOptions(int imeOptions) {}
    public void setOnEditorActionListener(OnEditorActionListener l) {}
    public interface OnEditorActionListener { boolean onEditorAction(TextView v, int actionId, android.view.KeyEvent event); }
    public void setError(CharSequence error) {}
    public void setError(CharSequence error, android.graphics.drawable.Drawable icon) {}
}
