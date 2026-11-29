package android.app;

import android.content.Context;
import android.os.Parcelable;
import android.view.View;

import java.util.List;
import java.util.Map;

public abstract class SharedElementCallback {
    public SharedElementCallback() {}

    public void onSharedElementStart(List<String> sharedElementNames,
                                     List<View> sharedElements, List<View> sharedElementSnapshots) {}

    public void onSharedElementEnd(List<String> sharedElementNames,
                                   List<View> sharedElements, List<View> sharedElementSnapshots) {}

    public void onRejectSharedElements(List<View> rejectedSharedElements) {}

    public void onMapSharedElements(List<String> names, Map<String, View> sharedElements) {}

    public Parcelable onCaptureSharedElementSnapshot(View sharedElement, Map<String, Object> viewToGlobalMatrix,
                                                     Map<String, Object> screenBounds) {
        return null;
    }

    public View onCreateSnapshotView(Context context, Parcelable snapshot) {
        return null;
    }

    public interface OnSharedElementsReadyListener {
        void onSharedElementsReady();
    }
}
