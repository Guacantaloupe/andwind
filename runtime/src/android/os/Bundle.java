package android.os;

import java.io.Serializable;

public class Bundle extends BaseBundle implements Parcelable, Serializable {

    public Bundle() {}

    public Bundle(Bundle b) {
        super(b);
    }

    public Bundle(int capacity) {}

    @Override
    public int describeContents() { return 0; }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(size());
        for (java.util.Map.Entry<String, Object> e : map.entrySet()) {
            dest.writeString(e.getKey());
            dest.writeValue(e.getValue());
        }
    }
}
