package com.appsflyer;

import android.content.Context;
import java.util.Map;

/**
 * AppsFlyerLib 最小桩：单例 + 全 no-op，让启动路径通过（归因功能不可用）。
 * 放在运行时 jar 中，借助父加载器优先遮蔽应用侧的桩。
 */
public class AppsFlyerLib {
    private static volatile AppsFlyerLib sInstance;

    public AppsFlyerLib() {}

    public static synchronized AppsFlyerLib getInstance() {
        if (sInstance == null) {
            sInstance = new AppsFlyerLib();
        }
        return sInstance;
    }

    public static String getHostPrefix() { return "appsflyer"; }
    public static String getAppsFlyerUID(Context context) { return "andwind-stub-uid"; }

    public void updateServerUninstallToken(Context context, String token) {}
    public void start() {}
    public void setDeepLinkTimeout(long millis) {}
    public boolean isStopped() { return false; }
    public void setLogLevel(com.appsflyer.AFLogger.LogLevel level) {}
    public void setAndroidIdData(String id) {}
    public void registerSessionReadyListener(com.appsflyer.share.SessionReadyListener listener) {}
    public void collectDataFromLauncherActivity(android.app.Activity activity) {}
    public void setDebugLog(boolean enabled) {}
    public void setCustomerUserId(String id) {}
    public void logEvent(Context context, String name, Map<String, Object> params) {}
    public void logEvent(Context context, String name, Map<String, Object> params,
                         com.appsflyer.share.attribution.AppsFlyerRequestListener requestListener) {}
    public String init(String key,
                       com.appsflyer.share.AppsFlyerConversionListener conversionListener,
                       Context context) {
        return key;
    }
}
