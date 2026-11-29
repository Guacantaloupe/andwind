package android.content;

public class ComponentName implements android.os.Parcelable, java.io.Serializable {
    private final String mPackage;
    private final String mClass;

    public ComponentName(String pkg, String cls) {
        mPackage = pkg;
        mClass = cls;
    }

    public ComponentName(Context pkg, String cls) {
        this(pkg.getPackageName(), cls);
    }

    public ComponentName(Context pkg, Class<?> cls) {
        this(pkg.getPackageName(), cls.getName());
    }

    public String getPackageName() {
        return mPackage;
    }

    public String getClassName() {
        return mClass;
    }

    public String getShortClassName() {
        int idx = mClass.lastIndexOf('.');
        return idx < 0 ? mClass : mClass.substring(idx + 1);
    }

    public static ComponentName unflattenFromString(String flattened) {
        if (flattened == null) {
            return null;
        }
        int idx = flattened.indexOf('/');
        if (idx < 0) {
            return new ComponentName(flattened, "");
        }
        return new ComponentName(flattened.substring(0, idx), flattened.substring(idx + 1));
    }

    public String flattenToString() {
        return mPackage + "/" + mClass;
    }

    public String flattenToShortString() {
        return mPackage + "/." + getShortClassName();
    }

    @Override
    public String toString() {
        return "ComponentInfo{" + mPackage + "/" + mClass + "}";
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(android.os.Parcel dest, int flags) {
        dest.writeString(mPackage);
        dest.writeString(mClass);
    }
}
