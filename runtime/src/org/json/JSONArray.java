package org.json;

import java.util.ArrayList;
import java.util.List;

public class JSONArray {
    private final List<Object> list = new ArrayList<>();

    public JSONArray() {}

    public int length() { return list.size(); }

    public JSONArray put(Object value) { list.add(value); return this; }
    public JSONArray put(int value) { return put(Integer.valueOf(value)); }
    public JSONArray put(long value) { return put(Long.valueOf(value)); }
    public JSONArray put(boolean value) { return put(Boolean.valueOf(value)); }
    public JSONArray put(double value) { return put(Double.valueOf(value)); }

    public Object opt(int index) { return index >= 0 && index < list.size() ? list.get(index) : null; }

    public Object get(int index) throws JSONException {
        Object v = opt(index);
        if (v == null) throw new JSONException("Index " + index + " out of range");
        return v;
    }

    public String optString(int index) { return optString(index, ""); }
    public String optString(int index, String fallback) {
        Object v = opt(index);
        return v != null ? v.toString() : fallback;
    }

    public int optInt(int index) { return optInt(index, 0); }
    public int optInt(int index, int fallback) {
        Object v = opt(index);
        if (v instanceof Number) return ((Number) v).intValue();
        if (v != null) try { return Integer.parseInt(v.toString()); } catch (Exception ignored) {}
        return fallback;
    }

    public long optLong(int index) { return optLong(index, 0L); }
    public long optLong(int index, long fallback) {
        Object v = opt(index);
        if (v instanceof Number) return ((Number) v).longValue();
        if (v != null) try { return Long.parseLong(v.toString()); } catch (Exception ignored) {}
        return fallback;
    }

    public boolean optBoolean(int index) { return optBoolean(index, false); }
    public boolean optBoolean(int index, boolean fallback) {
        Object v = opt(index);
        if (v instanceof Boolean) return ((Boolean) v).booleanValue();
        if (v != null) return Boolean.parseBoolean(v.toString());
        return fallback;
    }

    public JSONObject optJSONObject(int index) {
        Object v = opt(index);
        return v instanceof JSONObject ? (JSONObject) v : null;
    }

    public JSONArray optJSONArray(int index) {
        Object v = opt(index);
        return v instanceof JSONArray ? (JSONArray) v : null;
    }

    @Override
    public String toString() { return list.toString(); }
}
