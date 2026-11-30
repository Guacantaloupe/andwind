package com.appsflyer.share.attribution;

public interface AppsFlyerRequestListener {
    void onSuccess();
    void onError(int errorCode, String errorDescription);
}
