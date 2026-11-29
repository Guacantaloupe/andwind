package android.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Parcelable;
import android.view.View;

public class ActivityOptions {
    private ActivityOptions() {}

    public static ActivityOptions makeCustomAnimation(Context context, int enterResId, int exitResId) {
        return new ActivityOptions();
    }

    public static ActivityOptions makeScaleUpAnimation(View source, int startX, int startY, int startWidth, int startHeight) {
        return new ActivityOptions();
    }

    public static ActivityOptions makeThumbnailScaleUpAnimation(View source, Bitmap thumbnail, int startX, int startY) {
        return new ActivityOptions();
    }

    public static ActivityOptions makeSceneTransitionAnimation(Activity activity, View sharedElement, String sharedElementName) {
        return new ActivityOptions();
    }

    public static ActivityOptions makeSceneTransitionAnimation(Activity activity, android.util.Pair<View, String>... sharedElements) {
        return new ActivityOptions();
    }

    public static ActivityOptions makeClipRevealAnimation(View source, int startX, int startY, int width, int height) {
        return new ActivityOptions();
    }

    public static ActivityOptions makeBasic() {
        return new ActivityOptions();
    }

    public android.os.Bundle toBundle() {
        return new android.os.Bundle();
    }
}
