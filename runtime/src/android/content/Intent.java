package android.content;

import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class Intent implements Parcelable, Serializable {
    public static final String ACTION_MAIN = "android.intent.action.MAIN";
    public static final String ACTION_VIEW = "android.intent.action.VIEW";
    public static final String ACTION_SEND = "android.intent.action.SEND";
    public static final String ACTION_DIAL = "android.intent.action.DIAL";
    public static final String ACTION_CALL = "android.intent.action.CALL";
    public static final String ACTION_EDIT = "android.intent.action.EDIT";
    public static final String ACTION_INSERT = "android.intent.action.INSERT";
    public static final String ACTION_DELETE = "android.intent.action.DELETE";
    public static final String ACTION_RUN = "android.intent.action.RUN";
    public static final String ACTION_SYNC = "android.intent.action.SYNC";
    public static final String ACTION_PICK = "android.intent.action.PICK";
    public static final String ACTION_SEARCH = "android.intent.action.SEARCH";
    public static final String ACTION_WEB_SEARCH = "android.intent.action.WEB_SEARCH";
    public static final String ACTION_BOOT_COMPLETED = "android.intent.action.BOOT_COMPLETED";
    public static final String ACTION_PACKAGE_ADDED = "android.intent.action.PACKAGE_ADDED";
    public static final String ACTION_PACKAGE_REMOVED = "android.intent.action.PACKAGE_REMOVED";
    public static final String ACTION_PACKAGE_REPLACED = "android.intent.action.PACKAGE_REPLACED";
    public static final String ACTION_PACKAGE_CHANGED = "android.intent.action.PACKAGE_CHANGED";
    public static final String ACTION_PACKAGE_RESTARTED = "android.intent.action.PACKAGE_RESTARTED";
    public static final String ACTION_PACKAGE_DATA_CLEARED = "android.intent.action.PACKAGE_DATA_CLEARED";
    public static final String ACTION_UID_REMOVED = "android.intent.action.UID_REMOVED";
    public static final String ACTION_BATTERY_CHANGED = "android.intent.action.BATTERY_CHANGED";
    public static final String ACTION_POWER_CONNECTED = "android.intent.action.ACTION_POWER_CONNECTED";
    public static final String ACTION_POWER_DISCONNECTED = "android.intent.action.ACTION_POWER_DISCONNECTED";
    public static final String ACTION_SHUTDOWN = "android.intent.action.ACTION_SHUTDOWN";
    public static final String ACTION_SCREEN_ON = "android.intent.action.SCREEN_ON";
    public static final String ACTION_SCREEN_OFF = "android.intent.action.SCREEN_OFF";
    public static final String ACTION_USER_PRESENT = "android.intent.action.USER_PRESENT";
    public static final String ACTION_TIME_TICK = "android.intent.action.TIME_TICK";
    public static final String ACTION_TIME_CHANGED = "android.intent.action.TIME_SET";
    public static final String ACTION_DATE_CHANGED = "android.intent.action.DATE_CHANGED";
    public static final String ACTION_TIMEZONE_CHANGED = "android.intent.action.TIMEZONE_CHANGED";
    public static final String ACTION_ALARM_CHANGED = "android.intent.action.ALARM_CHANGED";
    public static final String ACTION_MEDIA_MOUNTED = "android.intent.action.MEDIA_MOUNTED";
    public static final String ACTION_MEDIA_UNMOUNTED = "android.intent.action.MEDIA_UNMOUNTED";
    public static final String ACTION_MEDIA_SCANNER_STARTED = "android.intent.action.MEDIA_SCANNER_STARTED";
    public static final String ACTION_MEDIA_SCANNER_FINISHED = "android.intent.action.MEDIA_SCANNER_FINISHED";
    public static final String ACTION_MEDIA_EJECT = "android.intent.action.MEDIA_EJECT";
    public static final String ACTION_MEDIA_BUTTON = "android.intent.action.MEDIA_BUTTON";
    public static final String ACTION_CAMERA_BUTTON = "android.intent.action.CAMERA_BUTTON";
    public static final String ACTION_CLOSE_SYSTEM_DIALOGS = "android.intent.action.CLOSE_SYSTEM_DIALOGS";
    public static final String ACTION_GET_CONTENT = "android.intent.action.GET_CONTENT";
    public static final String ACTION_CHOOSER = "android.intent.action.CHOOSER";
    public static final String ACTION_SENDTO = "android.intent.action.SENDTO";
    public static final String ACTION_ANSWER = "android.intent.action.ANSWER";
    public static final String ACTION_ATTACH_DATA = "android.intent.action.ATTACH_DATA";
    public static final String ACTION_INSERT_OR_EDIT = "android.intent.action.INSERT_OR_EDIT";
    public static final String ACTION_PICK_ACTIVITY = "android.intent.action.PICK_ACTIVITY";
    public static final String ACTION_FACTORY_TEST = "android.intent.action.FACTORY_TEST";
    public static final String ACTION_SEARCH_LONG_PRESS = "android.intent.action.SEARCH_LONG_PRESS";
    public static final String ACTION_APP_ERROR = "android.intent.action.APP_ERROR";
    public static final String ACTION_POWER_USAGE_SUMMARY = "android.intent.action.POWER_USAGE_SUMMARY";
    public static final String ACTION_UPGRADE_SETUP = "android.intent.action.UPGRADE_SETUP";
    public static final String ACTION_MANAGE_NETWORK_USAGE = "android.intent.action.MANAGE_NETWORK_USAGE";
    public static final String ACTION_INSTALL_PACKAGE = "android.intent.action.INSTALL_PACKAGE";
    public static final String ACTION_UNINSTALL_PACKAGE = "android.intent.action.UNINSTALL_PACKAGE";
    public static final String ACTION_LOCALE_CHANGED = "android.intent.action.LOCALE_CHANGED";
    public static final String ACTION_CLEAR_APP_CACHE = "android.intent.action.CLEAR_APP_CACHE";
    public static final String ACTION_CLEAR_APP_USER_DATA = "android.intent.action.CLEAR_APP_USER_DATA";
    public static final String ACTION_MANAGE_PACKAGE_STORAGE = "android.intent.action.MANAGE_PACKAGE_STORAGE";
    public static final String ACTION_VIEW_DOWNLOADS = "android.intent.action.VIEW_DOWNLOADS";
    public static final String ACTION_PROVIDER_CHANGED = "android.intent.action.PROVIDER_CHANGED";
    public static final String ACTION_HEADSET_PLUG = "android.intent.action.HEADSET_PLUG";
    public static final String ACTION_INPUT_METHOD_CHANGED = "android.intent.action.INPUT_METHOD_CHANGED";
    public static final String ACTION_SET_WALLPAPER = "android.intent.action.SET_WALLPAPER";
    public static final String ACTION_BUG_REPORT = "android.intent.action.BUG_REPORT";
    public static final String ACTION_DEFAULT = "android.intent.action.VIEW";
    public static final String ACTION_HOME = "android.intent.action.HOME";
    public static final String ACTION_ALL_APPS = "android.intent.action.ALL_APPS";
    public static final String ACTION_CREATE_SHORTCUT = "android.intent.action.CREATE_SHORTCUT";
    public static final String ACTION_DREAM = "android.intent.action.DREAM";
    public static final String ACTION_ASSIST = "android.intent.action.ASSIST";
    public static final String ACTION_VOICE_ASSIST = "android.intent.action.VOICE_ASSIST";
    public static final String ACTION_WEBVIEW_SETTINGS = "android.intent.action.WEBVIEW_SETTINGS";
    public static final String ACTION_SYSTEM_TUTORIAL = "android.intent.action.SYSTEM_TUTORIAL";
    public static final String ACTION_SET_TIMER = "android.intent.action.SET_TIMER";
    public static final String ACTION_SET_ALARM = "android.intent.action.SET_ALARM";
    public static final String ACTION_SHOW_ALARMS = "android.intent.action.SHOW_ALARMS";
    public static final String ACTION_SNOOZE_ALARM = "android.intent.action.SNOOZE_ALARM";
    public static final String ACTION_DISMISS_ALARM = "android.intent.action.DISMISS_ALARM";
    public static final String ACTION_ALARM_DISMISS = "android.intent.action.ALARM_DISMISS";
    public static final String ACTION_ALARM_SNOOZE = "android.intent.action.ALARM_SNOOZE";
    public static final String ACTION_ALARM_DONE = "android.intent.action.ALARM_DONE";
    public static final String ACTION_KILL_BACKGROUND_PROCESSES = "android.intent.action.KILL_BACKGROUND_PROCESSES";
    public static final String ACTION_QUICK_CLOCK = "android.intent.action.QUICK_CLOCK";
    public static final String ACTION_SHOW_CLOCK = "android.intent.action.SHOW_CLOCK";
    public static final String ACTION_OPEN_DOCUMENT = "android.intent.action.OPEN_DOCUMENT";
    public static final String ACTION_CREATE_DOCUMENT = "android.intent.action.CREATE_DOCUMENT";
    public static final String ACTION_OPEN_DOCUMENT_TREE = "android.intent.action.OPEN_DOCUMENT_TREE";
    public static final String ACTION_REBOOT = "android.intent.action.REBOOT";
    public static final String ACTION_DOCK_EVENT = "android.intent.action.DOCK_EVENT";

    public static final String CATEGORY_DEFAULT = "android.intent.category.DEFAULT";
    public static final String CATEGORY_BROWSABLE = "android.intent.category.BROWSABLE";
    public static final String CATEGORY_ALTERNATIVE = "android.intent.category.ALTERNATIVE";
    public static final String CATEGORY_SELECTED_ALTERNATIVE = "android.intent.category.SELECTED_ALTERNATIVE";
    public static final String CATEGORY_TAB = "android.intent.category.TAB";
    public static final String CATEGORY_LAUNCHER = "android.intent.category.LAUNCHER";
    public static final String CATEGORY_INFO = "android.intent.category.INFO";
    public static final String CATEGORY_HOME = "android.intent.category.HOME";
    public static final String CATEGORY_PREFERENCE = "android.intent.category.PREFERENCE";
    public static final String CATEGORY_DEVELOPMENT_PREFERENCE = "android.intent.category.DEVELOPMENT_PREFERENCE";
    public static final String CATEGORY_EMBED = "android.intent.category.EMBED";
    public static final String CATEGORY_APP_MARKET = "android.intent.category.APP_MARKET";
    public static final String CATEGORY_MONKEY = "android.intent.category.MONKEY";
    public static final String CATEGORY_TEST = "android.intent.category.TEST";
    public static final String CATEGORY_UNIT_TEST = "android.intent.category.UNIT_TEST";
    public static final String CATEGORY_SAMPLE_CODE = "android.intent.category.SAMPLE_CODE";
    public static final String CATEGORY_OPENABLE = "android.intent.category.OPENABLE";
    public static final String CATEGORY_FRAMEWORK_INSTRUMENTATION_TEST = "android.intent.category.FRAMEWORK_INSTRUMENTATION_TEST";
    public static final String CATEGORY_CAR_DOCK = "android.intent.category.CAR_DOCK";
    public static final String CATEGORY_DESK_DOCK = "android.intent.category.DESK_DOCK";
    public static final String CATEGORY_LE_DESK_DOCK = "android.intent.category.LE_DESK_DOCK";
    public static final String CATEGORY_HE_DESK_DOCK = "android.intent.category.HE_DESK_DOCK";
    public static final String CATEGORY_CAR_MODE = "android.intent.category.CAR_MODE";
    public static final String CATEGORY_VR_HOME = "android.intent.category.VR_HOME";

    public static final String EXTRA_TEMPLATE = "android.intent.extra.TEMPLATE";
    public static final String EXTRA_TEXT = "android.intent.extra.TEXT";
    public static final String EXTRA_HTML_TEXT = "android.intent.extra.HTML_TEXT";
    public static final String EXTRA_STREAM = "android.intent.extra.STREAM";
    public static final String EXTRA_EMAIL = "android.intent.extra.EMAIL";
    public static final String EXTRA_CC = "android.intent.extra.CC";
    public static final String EXTRA_BCC = "android.intent.extra.BCC";
    public static final String EXTRA_SUBJECT = "android.intent.extra.SUBJECT";
    public static final String EXTRA_TITLE = "android.intent.extra.TITLE";
    public static final String EXTRA_TITLE_COLOR = "android.intent.extra.TITLE_COLOR";
    public static final String EXTRA_CREATE_IMMEDIATELY = "android.intent.extra.CREATE_IMMEDIATELY";
    public static final String EXTRA_PHONE_NUMBER = "android.intent.extra.PHONE_NUMBER";
    public static final String EXTRA_UID = "android.intent.extra.UID";
    public static final String EXTRA_ALARM_COUNT = "android.intent.extra.ALARM_COUNT";
    public static final String EXTRA_DONT_KILL_APP = "android.intent.extra.DONT_KILL_APP";
    public static final String EXTRA_REMOTE_INTENT_TOKEN = "android.intent.extra.REMOTE_INTENT_TOKEN";
    public static final String EXTRA_CHANGED_COMPONENT_NAME = "android.intent.extra.changed_component_name";
    public static final String EXTRA_DATA_REMOVED = "android.intent.extra.DATA_REMOVED";
    public static final String EXTRA_REPLACING = "android.intent.extra.REPLACING";
    public static final String EXTRA_RESTRICTIONS_LIST = "android.intent.extra.restrictions_list";
    public static final String EXTRA_RESTRICTIONS_BUNDLE = "android.intent.extra.restrictions_bundle";
    public static final String EXTRA_RESTRICTIONS_INTENT = "android.intent.extra.restrictions_intent";
    public static final String EXTRA_MIME_TYPES = "android.intent.extra.MIME_TYPES";
    public static final String EXTRA_UNAVAILABLE = "android.intent.extra.UNAVAILABLE";
    public static final String EXTRA_TEMPLATE_TEXT = "android.intent.extra.TEMPLATE_TEXT";
    public static final String EXTRA_TEMPLATE_HTML_TEXT = "android.intent.extra.TEMPLATE_HTML_TEXT";
    public static final String EXTRA_LOCAL_ONLY = "android.intent.extra.LOCAL_ONLY";
    public static final String EXTRA_GRANT_READ_PERMISSIONS = "android.intent.extra.GRANT_READ_PERMISSIONS";
    public static final String EXTRA_GRANT_WRITE_PERMISSIONS = "android.intent.extra.GRANT_WRITE_PERMISSIONS";
    public static final String EXTRA_PROCESS_TEXT = "android.intent.extra.PROCESS_TEXT";
    public static final String EXTRA_PROCESS_TEXT_READONLY = "android.intent.extra.PROCESS_TEXT_READONLY";
    public static final String EXTRA_EXCLUDE_COMPONENTS = "android.intent.extra.EXCLUDE_COMPONENTS";
    public static final String EXTRA_PACKAGE_NAME = "android.intent.extra.PACKAGE_NAME";
    public static final String EXTRA_USER_HANDLE = "android.intent.extra.USER_HANDLE";
    public static final String EXTRA_SHUTDOWN_USERSPACE_ONLY = "android.intent.extra.SHUTDOWN_USERSPACE_ONLY";
    public static final String EXTRA_TIME = "android.intent.extra.TIME";
    public static final String EXTRA_TIMEZONE = "android.intent.extra.TIMEZONE";
    public static final String EXTRA_DURATION_MILLIS = "android.intent.extra.DURATION_MILLIS";
    public static final String EXTRA_MESSAGE_ID = "android.intent.extra.MESSAGE_ID";
    public static final String EXTRA_MESSAGES = "android.intent.extra.MESSAGES";
    public static final String EXTRA_FORCE_CREATE = "android.intent.extra.FORCE_CREATE";
    public static final String EXTRA_FORCE_CREATE_TASK = "android.intent.extra.FORCE_CREATE_TASK";
    public static final String EXTRA_FORCE_CREATE_MULTIWINDOW = "android.intent.extra.FORCE_CREATE_MULTIWINDOW";
    public static final String EXTRA_FORCE_CREATE_MULTITASK = "android.intent.extra.FORCE_CREATE_MULTITASK";
    public static final String EXTRA_TASK_ID = "android.intent.extra.TASK_ID";
    public static final String EXTRA_TASK_DESCRIPTION = "android.intent.extra.TASK_DESCRIPTION";
    public static final String EXTRA_TASK_SNAPSHOT = "android.intent.extra.TASK_SNAPSHOT";
    public static final String EXTRA_TASK_STATE = "android.intent.extra.TASK_STATE";
    public static final String EXTRA_TASK_PINNED = "android.intent.extra.TASK_PINNED";
    public static final String EXTRA_TASK_AFFINITY = "android.intent.extra.TASK_AFFINITY";
    public static final String EXTRA_EXCLUDE_RECENTS = "android.intent.extra.EXCLUDE_RECENTS";
    public static final String EXTRA_INDEX = "android.intent.extra.INDEX";
    public static final String EXTRA_BOOLEAN_LABEL = "android.intent.extra.BOOLEAN_LABEL";
    public static final String EXTRA_LONG_LABEL = "android.intent.extra.LONG_LABEL";
    public static final String EXTRA_SHORT_LABEL = "android.intent.extra.SHORT_LABEL";
    public static final String EXTRA_NAME = "android.intent.extra.NAME";
    public static final String EXTRA_ARGS = "android.intent.extra.ARGS";
    public static final String EXTRA_RETURN_RESULT = "android.intent.extra.RETURN_RESULT";
    public static final String EXTRA_LIST_NAVIGATOR = "android.intent.extra.LIST_NAVIGATOR";
    public static final String EXTRA_KEY_EVENT = "android.intent.extra.KEY_EVENT";
    public static final String EXTRA_KEY_CONFIRM = "android.intent.extra.KEY_CONFIRM";
    public static final String EXTRA_INITIAL_INTENTS = "android.intent.extra.INITIAL_INTENTS";
    public static final String EXTRA_INTENT = "android.intent.extra.INTENT";
    public static final String EXTRA_SHORTCUT_NAME = "android.intent.extra.shortcut.NAME";
    public static final String EXTRA_SHORTCUT_ICON = "android.intent.extra.shortcut.ICON";
    public static final String EXTRA_SHORTCUT_INTENT = "android.intent.extra.shortcut.INTENT";
    public static final String EXTRA_ALARM_DAY = "android.intent.extra.alarm.DAY";
    public static final String EXTRA_ALARM_HOUR = "android.intent.extra.alarm.HOUR";
    public static final String EXTRA_ALARM_MINUTES = "android.intent.extra.alarm.MINUTES";
    public static final String EXTRA_ALARM_MESSAGE = "android.intent.extra.alarm.MESSAGE";
    public static final String EXTRA_ALARM_ALL_DAYS = "android.intent.extra.alarm.ALL_DAYS";
    public static final String EXTRA_ALARM_REPEAT_DAYS = "android.intent.extra.alarm.REPEAT_DAYS";
    public static final String EXTRA_RINGTONE = "android.intent.extra.ringtone";
    public static final String EXTRA_RINGTONE_SHOW_SILENT = "android.intent.extra.ringtone.SHOW_SILENT";
    public static final String EXTRA_RINGTONE_SHOW_DEFAULT = "android.intent.extra.ringtone.SHOW_DEFAULT";
    public static final String EXTRA_RINGTONE_TYPE = "android.intent.extra.ringtone.TYPE";
    public static final String EXTRA_RINGTONE_DEFAULT_URI = "android.intent.extra.ringtone.DEFAULT_URI";
    public static final String EXTRA_RINGTONE_EXISTING_URI = "android.intent.extra.ringtone.EXISTING_URI";
    public static final String EXTRA_RINGTONE_PICKED_URI = "android.intent.extra.ringtone.PICKED_URI";
    public static final String EXTRA_KEY_ID = "android.intent.extra.KEY_ID";
    public static final String EXTRA_CLIENT_LABEL = "android.intent.extra.CLIENT_LABEL";
    public static final String EXTRA_CLIENT_INTENT = "android.intent.extra.CLIENT_INTENT";
    public static final String EXTRA_LOCALE = "android.intent.extra.LOCALE";
    public static final String EXTRA_SUPPORTED_LOCALES = "android.intent.extra.SUPPORTED_LOCALES";
    public static final String EXTRA_KEEP_WIFI_ON = "android.intent.extra.KEEP_WIFI_ON";
    public static final String EXTRA_SKIP_CONFIRMATION = "android.intent.extra.SKIP_CONFIRMATION";
    public static final String EXTRA_SKIP_INIT = "android.intent.extra.SKIP_INIT";
    public static final String EXTRA_DOCK_STATE = "android.intent.extra.DOCK_STATE";
    public static final String EXTRA_BUG_REPORT = "android.intent.extra.BUG_REPORT";
    public static final String EXTRA_USER_INITIATED = "android.intent.extra.USER_INITIATED";
    public static final String EXTRA_TIME_PREF_24_HOUR_FORMAT = "android.intent.extra.TIME_PREF_24_HOUR_FORMAT";
    public static final String EXTRA_TIME_FORMAT = "android.intent.extra.TIME_FORMAT";
    public static final String EXTRA_IS_MUTED = "android.intent.extra.IS_MUTED";
    public static final String EXTRA_VOLUME_STREAM_TYPE = "android.intent.extra.VOLUME_STREAM_TYPE";
    public static final String EXTRA_VOLUME_STREAM_VALUE = "android.intent.extra.VOLUME_STREAM_VALUE";
    public static final String EXTRA_KEY_STREAM_TYPE = "android.intent.extra.KEY_STREAM_TYPE";
    public static final String EXTRA_KEY_STREAM_VALUE = "android.intent.extra.KEY_STREAM_VALUE";
    public static final String EXTRA_KEY_ACTION = "android.intent.extra.KEY_ACTION";
    public static final String EXTRA_KEY_FLAGS = "android.intent.extra.KEY_FLAGS";
    public static final String EXTRA_KEY_CODE = "android.intent.extra.KEY_CODE";
    public static final String EXTRA_KEY_SCANCODE = "android.intent.extra.KEY_SCANCODE";
    public static final String EXTRA_KEY_META = "android.intent.extra.KEY_META";
    public static final String EXTRA_KEY_EVENT_TIME = "android.intent.extra.KEY_EVENT_TIME";
    public static final String EXTRA_KEY_DOWN_TIME = "android.intent.extra.KEY_DOWN_TIME";
    public static final String EXTRA_KEY_NUMBER = "android.intent.extra.KEY_NUMBER";
    public static final String EXTRA_KEY_LABEL = "android.intent.extra.KEY_LABEL";
    public static final String EXTRA_KEY_CHARS = "android.intent.extra.KEY_CHARS";
    public static final String EXTRA_KEY_REPEAT = "android.intent.extra.KEY_REPEAT";
    public static final String EXTRA_KEY_DEVICE_ID = "android.intent.extra.KEY_DEVICE_ID";
    public static final String EXTRA_KEY_SOURCE = "android.intent.extra.KEY_SOURCE";
    public static final String EXTRA_KEY_UNICODE = "android.intent.extra.KEY_UNICODE";
    public static final String EXTRA_KEY_MODIFIERS = "android.intent.extra.KEY_MODIFIERS";
    public static final String EXTRA_KEY_ACTION_UP = "android.intent.extra.KEY_ACTION_UP";
    public static final String EXTRA_KEY_LONG_PRESS = "android.intent.extra.KEY_LONG_PRESS";
    public static final String EXTRA_KEY_CANCEL = "android.intent.extra.KEY_CANCEL";
    public static final String EXTRA_KEY_CLEARED = "android.intent.extra.KEY_CLEARED";
    public static final String EXTRA_KEY_INJECTED = "android.intent.extra.KEY_INJECTED";
    public static final String EXTRA_KEY_TRIAGE_TIME = "android.intent.extra.KEY_TRIAGE_TIME";
    public static final String EXTRA_KEY_HANDLED = "android.intent.extra.KEY_HANDLED";
    public static final String EXTRA_KEY_DISMISS_TIMESTAMP = "android.intent.extra.KEY_DISMISS_TIMESTAMP";
    public static final String EXTRA_KEY_RESULT = "android.intent.extra.KEY_RESULT";
    public static final String EXTRA_KEY_RESULT_CODE = "android.intent.extra.KEY_RESULT_CODE";
    public static final String EXTRA_KEY_RESULT_DATA = "android.intent.extra.KEY_RESULT_DATA";
    public static final String EXTRA_KEY_COMPONENT_NAME = "android.intent.extra.KEY_COMPONENT_NAME";
    public static final String EXTRA_KEY_PACKAGE_NAME = "android.intent.extra.KEY_PACKAGE_NAME";
    public static final String EXTRA_KEY_CLASS_NAME = "android.intent.extra.KEY_CLASS_NAME";
    public static final String EXTRA_KEY_PROCESS_NAME = "android.intent.extra.KEY_PROCESS_NAME";
    public static final String EXTRA_KEY_USER_ID = "android.intent.extra.KEY_USER_ID";
    public static final String EXTRA_KEY_CALLING_UID = "android.intent.extra.KEY_CALLING_UID";
    public static final String EXTRA_KEY_CALLING_PID = "android.intent.extra.KEY_CALLING_PID";
    public static final String EXTRA_KEY_CALLING_PACKAGE = "android.intent.extra.KEY_CALLING_PACKAGE";
    public static final String EXTRA_KEY_CALLING_FEATURE_ID = "android.intent.extra.KEY_CALLING_FEATURE_ID";
    public static final String EXTRA_KEY_CALLING_ACTIVITY = "android.intent.extra.KEY_CALLING_ACTIVITY";
    public static final String EXTRA_KEY_TASK_ID = "android.intent.extra.KEY_TASK_ID";
    public static final String EXTRA_KEY_WINDOWING_MODE = "android.intent.extra.KEY_WINDOWING_MODE";
    public static final String EXTRA_KEY_ACTIVITY_TYPE = "android.intent.extra.KEY_ACTIVITY_TYPE";
    public static final String EXTRA_KEY_LAUNCH_BOUNDS = "android.intent.extra.KEY_LAUNCH_BOUNDS";
    public static final String EXTRA_KEY_RESULT_RECEIVER = "android.intent.extra.KEY_RESULT_RECEIVER";
    public static final String EXTRA_KEY_INTENT_SENDER = "android.intent.extra.KEY_INTENT_SENDER";
    public static final String EXTRA_KEY_SHORTCUT_ID = "android.intent.extra.KEY_SHORTCUT_ID";
    public static final String EXTRA_KEY_CONTENT_ANNOTATIONS = "android.intent.extra.KEY_CONTENT_ANNOTATIONS";
    public static final String EXTRA_KEY_EXTRAS = "android.intent.extra.KEY_EXTRAS";
    public static final String EXTRA_KEY_SMART_REPLY_CHOICES = "android.intent.extra.KEY_SMART_REPLY_CHOICES";
    public static final String EXTRA_KEY_SMART_REPLY_TARGET_IDS = "android.intent.extra.KEY_SMART_REPLY_TARGET_IDS";
    public static final String EXTRA_KEY_SMART_REPLY_RESULT = "android.intent.extra.KEY_SMART_REPLY_RESULT";
    public static final String EXTRA_KEY_NOTIFICATION_CHANNEL_ID = "android.intent.extra.KEY_NOTIFICATION_CHANNEL_ID";
    public static final String EXTRA_KEY_NOTIFICATION_ID = "android.intent.extra.KEY_NOTIFICATION_ID";
    public static final String EXTRA_KEY_NOTIFICATION_TAG = "android.intent.extra.KEY_NOTIFICATION_TAG";
    public static final String EXTRA_KEY_NOTIFICATION = "android.intent.extra.KEY_NOTIFICATION";
    public static final String EXTRA_KEY_NOTIFICATION_CHANNEL = "android.intent.extra.KEY_NOTIFICATION_CHANNEL";
    public static final String EXTRA_KEY_NOTIFICATION_CHANNEL_GROUP = "android.intent.extra.KEY_NOTIFICATION_CHANNEL_GROUP";
    public static final String EXTRA_KEY_NOTIFICATION_CHANNEL_GROUPS = "android.intent.extra.KEY_NOTIFICATION_CHANNEL_GROUPS";
    public static final String EXTRA_KEY_NOTIFICATION_CHANNELS = "android.intent.extra.KEY_NOTIFICATION_CHANNELS";
    public static final String EXTRA_KEY_NOTIFICATION_POLICY = "android.intent.extra.KEY_NOTIFICATION_POLICY";
    public static final String EXTRA_KEY_NOTIFICATION_POLICY_ACCESS_GRANTED = "android.intent.extra.KEY_NOTIFICATION_POLICY_ACCESS_GRANTED";
    public static final String EXTRA_KEY_NOTIFICATION_POLICY_ACCESS_DENIED = "android.intent.extra.KEY_NOTIFICATION_POLICY_ACCESS_DENIED";
    public static final String EXTRA_KEY_NOTIFICATION_POLICY_ACCESS_CHANGED = "android.intent.extra.KEY_NOTIFICATION_POLICY_ACCESS_CHANGED";
    public static final String EXTRA_KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE = "android.intent.extra.KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE";
    public static final String EXTRA_KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_UID = "android.intent.extra.KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_UID";
    public static final String EXTRA_KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_NAME = "android.intent.extra.KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_NAME";
    public static final String EXTRA_KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_VERSION = "android.intent.extra.KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_VERSION";
    public static final String EXTRA_KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_SIGNATURE = "android.intent.extra.KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_SIGNATURE";
    public static final String EXTRA_KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_CERTIFICATE = "android.intent.extra.KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_CERTIFICATE";
    public static final String EXTRA_KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_INSTALLER = "android.intent.extra.KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_INSTALLER";
    public static final String EXTRA_KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_INSTALLER_CERTIFICATE = "android.intent.extra.KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_INSTALLER_CERTIFICATE";
    public static final String EXTRA_KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_INSTALLER_SIGNATURE = "android.intent.extra.KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_INSTALLER_SIGNATURE";
    public static final String EXTRA_KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_INSTALLER_VERSION = "android.intent.extra.KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_INSTALLER_VERSION";
    public static final String EXTRA_KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_INSTALLER_NAME = "android.intent.extra.KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_INSTALLER_NAME";
    public static final String EXTRA_KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_INSTALLER_PACKAGE = "android.intent.extra.KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_INSTALLER_PACKAGE";
    public static final String EXTRA_KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_INSTALLER_UID = "android.intent.extra.KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_INSTALLER_UID";
    public static final String EXTRA_KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_INSTALLER_FEATURE_ID = "android.intent.extra.KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_INSTALLER_FEATURE_ID";
    public static final String EXTRA_KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_INSTALLER_ATTRIBUTION_TAG = "android.intent.extra.KEY_NOTIFICATION_POLICY_ACCESS_CHANGED_PACKAGE_INSTALLER_ATTRIBUTION_TAG";

    public static final int FLAG_GRANT_READ_URI_PERMISSION = 0x00000001;
    public static final int FLAG_GRANT_WRITE_URI_PERMISSION = 0x00000002;
    public static final int FLAG_FROM_BACKGROUND = 0x00000004;
    public static final int FLAG_DEBUG_LOG_RESOLUTION = 0x00000008;
    public static final int FLAG_EXCLUDE_STOPPED_PACKAGES = 0x00000010;
    public static final int FLAG_INCLUDE_STOPPED_PACKAGES = 0x00000020;
    public static final int FLAG_ACTIVITY_NO_HISTORY = 0x40000000;
    public static final int FLAG_ACTIVITY_SINGLE_TOP = 0x20000000;
    public static final int FLAG_ACTIVITY_NEW_TASK = 0x10000000;
    public static final int FLAG_ACTIVITY_MULTIPLE_TASK = 0x08000000;
    public static final int FLAG_ACTIVITY_CLEAR_TOP = 0x04000000;
    public static final int FLAG_ACTIVITY_FORWARD_RESULT = 0x02000000;
    public static final int FLAG_ACTIVITY_PREVIOUS_IS_TOP = 0x01000000;
    public static final int FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS = 0x00800000;
    public static final int FLAG_ACTIVITY_BROUGHT_TO_FRONT = 0x00400000;
    public static final int FLAG_ACTIVITY_RESET_TASK_IF_NEEDED = 0x00200000;
    public static final int FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY = 0x00100000;
    public static final int FLAG_ACTIVITY_CLEAR_WHEN_TASK_RESET = 0x00080000;
    public static final int FLAG_ACTIVITY_NEW_DOCUMENT = 0x00080000;
    public static final int FLAG_ACTIVITY_NO_USER_ACTION = 0x00040000;
    public static final int FLAG_ACTIVITY_REORDER_TO_FRONT = 0X00020000;
    public static final int FLAG_ACTIVITY_NO_ANIMATION = 0X00010000;
    public static final int FLAG_ACTIVITY_CLEAR_TASK = 0X00008000;
    public static final int FLAG_ACTIVITY_TASK_ON_HOME = 0X00004000;
    public static final int FLAG_ACTIVITY_RETAIN_IN_RECENTS = 0x00002000;
    public static final int FLAG_ACTIVITY_LAUNCH_ADJACENT = 0x00001000;
    public static final int FLAG_ACTIVITY_MATCH_EXTERNAL = 0x00000800;
    public static final int FLAG_ACTIVITY_REQUIRE_NON_BROWSER = 0x00000400;
    public static final int FLAG_ACTIVITY_REQUIRE_DEFAULT = 0x00000200;
    public static final int FLAG_RECEIVER_REGISTERED_ONLY = 0x40000000;
    public static final int FLAG_RECEIVER_REPLACE_PENDING = 0x20000000;
    public static final int FLAG_RECEIVER_FOREGROUND = 0x10000000;
    public static final int FLAG_RECEIVER_NO_ABORT = 0x08000000;
    public static final int FLAG_RECEIVER_REGISTERED_ONLY_BEFORE_BOOT = 0x04000000;
    public static final int FLAG_RECEIVER_BOOT_UPGRADE = 0x02000000;
    public static final int FLAG_RECEIVER_INCLUDE_BACKGROUND = 0x01000000;
    public static final int FLAG_RECEIVER_EXCLUDE_BACKGROUND = 0x00800000;
    public static final int FLAG_RECEIVER_FROM_SHELL = 0x00400000;
    public static final int FLAG_RECEIVER_VISIBLE_TO_INSTANT_APPS = 0x00200000;
    public static final int FLAG_RECEIVER_OFFLOAD = 0x00100000;
    public static final int FLAG_RECEIVER_OFFLOAD_FOREGROUND = 0x00080000;

    private String mAction;
    private android.net.Uri mData;
    private String mType;
    private String mPackage;
    private ComponentName mComponent;
    private int mFlags;
    private final Bundle mExtras = new Bundle();

    public Intent() {}

    public Intent(String action) {
        mAction = action;
    }

    public Intent(String action, android.net.Uri uri) {
        mAction = action;
        mData = uri;
    }

    public Intent(Context packageContext, Class<?> cls) {
        mComponent = new ComponentName(packageContext, cls);
    }

    public Intent(String action, android.net.Uri uri, Context packageContext, Class<?> cls) {
        mAction = action;
        mData = uri;
        mComponent = new ComponentName(packageContext, cls);
    }

    public Intent(Intent intent) {
        mAction = intent.mAction;
        mData = intent.mData;
        mType = intent.mType;
        mPackage = intent.mPackage;
        mComponent = intent.mComponent;
        mFlags = intent.mFlags;
        mExtras.putAll(intent.mExtras);
    }

    public static Intent makeMainActivity(ComponentName mainActivity) {
        Intent intent = new Intent(ACTION_MAIN);
        intent.setComponent(mainActivity);
        intent.addCategory(CATEGORY_LAUNCHER);
        return intent;
    }

    public String getAction() {
        return mAction;
    }

    public Intent setAction(String action) {
        mAction = action;
        return this;
    }

    public android.net.Uri getData() {
        return mData;
    }

    public String getDataString() {
        return mData == null ? null : mData.toString();
    }

    public String getScheme() {
        return mData == null ? null : mData.getScheme();
    }

    public String getType() {
        return mType;
    }

    public String resolveType(Context context) {
        return mType;
    }

    public Intent setData(android.net.Uri data) {
        mData = data;
        return this;
    }

    public Intent setType(String type) {
        mType = type;
        return this;
    }

    public Intent setDataAndType(android.net.Uri data, String type) {
        mData = data;
        mType = type;
        return this;
    }

    public Intent addFlags(int flags) {
        mFlags |= flags;
        return this;
    }

    public Intent setFlags(int flags) {
        mFlags = flags;
        return this;
    }

    public int getFlags() {
        return mFlags;
    }

    public ComponentName getComponent() {
        return mComponent;
    }

    public Intent setComponent(ComponentName component) {
        mComponent = component;
        return this;
    }

    public String getPackage() {
        return mPackage;
    }

    public Intent setPackage(String packageName) {
        mPackage = packageName;
        return this;
    }

    public Intent addCategory(String category) {
        return this;
    }

    public boolean hasCategory(String category) {
        return false;
    }

    public java.util.Set<String> getCategories() {
        return new java.util.HashSet<>();
    }

    public Intent putExtra(String name, boolean value) {
        mExtras.putBoolean(name, value);
        return this;
    }

    public Intent putExtra(String name, byte value) {
        mExtras.putByte(name, value);
        return this;
    }

    public Intent putExtra(String name, char value) {
        mExtras.putChar(name, value);
        return this;
    }

    public Intent putExtra(String name, short value) {
        mExtras.putShort(name, value);
        return this;
    }

    public Intent putExtra(String name, int value) {
        mExtras.putInt(name, value);
        return this;
    }

    public Intent putExtra(String name, long value) {
        mExtras.putLong(name, value);
        return this;
    }

    public Intent putExtra(String name, float value) {
        mExtras.putFloat(name, value);
        return this;
    }

    public Intent putExtra(String name, double value) {
        mExtras.putDouble(name, value);
        return this;
    }

    public Intent putExtra(String name, String value) {
        mExtras.putString(name, value);
        return this;
    }

    public Intent putExtra(String name, CharSequence value) {
        mExtras.putString(name, value == null ? null : value.toString());
        return this;
    }

    public Intent putExtra(String name, Parcelable value) {
        mExtras.putParcelable(name, value);
        return this;
    }

    public Intent putExtra(String name, Bundle value) {
        mExtras.putBundle(name, value);
        return this;
    }

    public Intent putExtra(String name, Serializable value) {
        mExtras.putSerializable(name, value);
        return this;
    }

    public Intent putExtra(String name, String[] value) {
        mExtras.putStringArray(name, value);
        return this;
    }

    public Intent putExtra(String name, int[] value) {
        mExtras.putIntArray(name, value);
        return this;
    }

    public Intent putExtra(String name, long[] value) {
        mExtras.putLongArray(name, value);
        return this;
    }

    public Intent putExtras(Bundle extras) {
        mExtras.putAll(extras);
        return this;
    }

    public Intent putExtras(Intent src) {
        mExtras.putAll(src.mExtras);
        return this;
    }

    public Bundle getExtras() {
        return mExtras;
    }

    public Bundle getBundleExtra(String name) {
        return mExtras.getBundle(name);
    }

    public boolean getBooleanExtra(String name, boolean defaultValue) {
        return mExtras.getBoolean(name, defaultValue);
    }

    public byte getByteExtra(String name, byte defaultValue) {
        return mExtras.getByte(name, defaultValue);
    }

    public char getCharExtra(String name, char defaultValue) {
        return mExtras.getChar(name, defaultValue);
    }

    public short getShortExtra(String name, short defaultValue) {
        return mExtras.getShort(name, defaultValue);
    }

    public int getIntExtra(String name, int defaultValue) {
        return mExtras.getInt(name, defaultValue);
    }

    public long getLongExtra(String name, long defaultValue) {
        return mExtras.getLong(name, defaultValue);
    }

    public float getFloatExtra(String name, float defaultValue) {
        return mExtras.getFloat(name, defaultValue);
    }

    public double getDoubleExtra(String name, double defaultValue) {
        return mExtras.getDouble(name, defaultValue);
    }

    public String getStringExtra(String name) {
        return mExtras.getString(name);
    }

    public CharSequence getCharSequenceExtra(String name) {
        return mExtras.getCharSequence(name);
    }

    public Parcelable getParcelableExtra(String name) {
        return mExtras.getParcelable(name);
    }

    public Serializable getSerializableExtra(String name) {
        return mExtras.getSerializable(name);
    }

    public boolean hasExtra(String name) {
        return mExtras.containsKey(name);
    }

    public boolean removeExtra(String name) {
        if (mExtras.containsKey(name)) {
            mExtras.remove(name);
            return true;
        }
        return false;
    }

    public Intent setClass(Context packageContext, Class<?> cls) {
        mComponent = new ComponentName(packageContext, cls);
        return this;
    }

    public Intent setClassName(Context packageContext, String className) {
        mComponent = new ComponentName(packageContext.getPackageName(), className);
        return this;
    }

    public Intent setClassName(String packageName, String className) {
        mComponent = new ComponentName(packageName, className);
        return this;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Intent { ");
        if (mAction != null) {
            sb.append("act=").append(mAction).append(' ');
        }
        if (mData != null) {
            sb.append("dat=").append(mData).append(' ');
        }
        if (mComponent != null) {
            sb.append("cmp=").append(mComponent).append(' ');
        }
        sb.append('}');
        return sb.toString();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mAction);
        dest.writeString(mData == null ? null : mData.toString());
        dest.writeString(mType);
        dest.writeString(mPackage);
        dest.writeInt(mFlags);
        dest.writeBundle(mExtras);
    }

    public static Intent createIntent(Parcel in) {
        Intent intent = new Intent();
        return intent;
    }
}
