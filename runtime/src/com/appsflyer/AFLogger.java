package com.appsflyer;

public final class AFLogger {
    private AFLogger() {}

    public enum LogLevel {
        VERBOSE, DEBUG, INFO, WARNING, ERROR, NONE
    }

    public static void v(String message) {}
    public static void d(String message) {}
    public static void i(String message) {}
    public static void w(String message) {}
    public static void e(String message) {}
    public static void e(String message, Throwable t) {}
    public static void w(String message, Throwable t) {}
}
