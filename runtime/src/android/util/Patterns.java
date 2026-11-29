package android.util;

import java.util.regex.Pattern;

public class Patterns {
    private Patterns() {}
    public static final Pattern WEB_URL = Pattern.compile("(?i)" + "\\b" + "(?:https?://|www\\.)\\S+");
    public static final Pattern IP_ADDRESS = Pattern.compile("(?i)" + "\\b" + "(?:\\d{1,3}\\.){3}\\d{1,3}\\b");
    public static final Pattern DOMAIN_NAME = Pattern.compile("(?i)" + "\\b" + "[a-z0-9.-]+\\.[a-z]{2,}\\b");
    public static final Pattern EMAIL_ADDRESS = Pattern.compile("(?i)" + "\\b" + "[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}\\b");
    public static final Pattern PHONE = Pattern.compile("(?i)" + "\\b" + "\\+?\\d[\\d -]{7,}\\d\\b");
}
