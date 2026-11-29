package android.app;

import android.content.Context;
import android.content.DialogInterface;

public class AlertDialog extends Dialog {
    protected AlertDialog(Context context) { super(context); }
    protected AlertDialog(Context context, boolean cancelable, OnCancelListener cancelListener) { super(context); }
    public static class Builder {
        private final Context mContext;
        public Builder(Context context) { mContext = context; }
        public Builder setTitle(CharSequence title) { return this; }
        public Builder setTitle(int titleId) { return this; }
        public Builder setMessage(CharSequence message) { return this; }
        public Builder setMessage(int messageId) { return this; }
        public Builder setPositiveButton(CharSequence text, OnClickListener listener) { return this; }
        public Builder setNegativeButton(CharSequence text, OnClickListener listener) { return this; }
        public Builder setNeutralButton(CharSequence text, OnClickListener listener) { return this; }
        public Builder setPositiveButton(int textId, OnClickListener listener) { return this; }
        public Builder setNegativeButton(int textId, OnClickListener listener) { return this; }
        public Builder setNeutralButton(int textId, OnClickListener listener) { return this; }
        public Builder setCancelable(boolean cancelable) { return this; }
        public Builder setOnCancelListener(OnCancelListener onCancelListener) { return this; }
        public Builder setOnDismissListener(OnDismissListener onDismissListener) { return this; }
        public Builder setView(android.view.View view) { return this; }
        public AlertDialog create() { return new AlertDialog(mContext); }
        public AlertDialog show() { AlertDialog d = create(); d.show(); return d; }
    }
}
