package android.content;

public abstract class ContentResolver {
    private final Context mContext;

    public ContentResolver(Context context) {
        mContext = context;
    }

    public final Context getContext() {
        return mContext;
    }

    public String getType(android.net.Uri uri) {
        return null;
    }

    public android.database.Cursor query(android.net.Uri uri, String[] projection, String selection,
                                         String[] selectionArgs, String sortOrder) {
        return null;
    }
}
