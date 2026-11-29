package android.webkit;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

public class WebView extends View {
    public WebView(Context context) { super(context); }
    public WebView(Context context, AttributeSet attrs) { super(context, attrs); }
    public void loadUrl(String url) {}
    public void loadData(String data, String mimeType, String encoding) {}
    public void loadDataWithBaseURL(String baseUrl, String data, String mimeType, String encoding, String historyUrl) {}
    public void setWebViewClient(WebViewClient client) {}
    public void setWebChromeClient(WebChromeClient client) {}
    public String getUrl() { return null; }
    public void reload() {}
    public void stopLoading() {}
    public boolean canGoBack() { return false; }
    public void goBack() {}
    public void evaluateJavascript(String script, ValueCallback<String> resultCallback) {}
    public void addJavascriptInterface(Object object, String name) {}
    public void removeJavascriptInterface(String name) {}
    public void clearCache(boolean includeDiskFiles) {}
    public WebSettings getSettings() { return new WebSettings(); }
    public interface ValueCallback<T> { void onReceiveValue(T value); }
}
