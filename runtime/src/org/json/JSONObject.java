package org.json;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

public class JSONObject {
    private final Map<String, Object> map = new LinkedHashMap<>();

    public JSONObject() {}

    public JSONObject(String json) {
        // 最小实现：不做解析，保持空对象（里程碑阶段足够让启动路径通过）
    }

    public int length() { return map.size(); }

    public boolean has(String name) { return map.containsKey(name); }

    public Iterator<String> keys() { return map.keySet().iterator(); }

    public JSONObject put(String name, Object value) {
        map.put(name, value);
        return this;
    }

    public JSONObject put(String name, int value) { return put(name, Integer.valueOf(value)); }
    public JSONObject put(String name, long value) { return put(name, Long.valueOf(value)); }
    public JSONObject put(String name, boolean value) { return put(name, Boolean.valueOf(value)); }
    public JSONObject put(String name, double value) { return put(name, Double.valueOf(value)); }

    public Object opt(String name) { return map.get(name); }

    public Object get(String name) throws JSONException {
        Object v = map.get(name);
        if (v == null && !map.containsKey(name)) {
            throw new JSONException("No value for " + name);
        }
        return v;
    }

    public String optString(String name) { return optString(name, ""); }
    public String optString(String name, String fallback) {
        Object v = map.get(name);
        return v != null ? v.toString() : fallback;
    }

    public String getString(String name) throws JSONException {
        Object v = get(name);
        return v != null ? v.toString() : null;
    }

    public int optInt(String name) { return optInt(name, 0); }
    public int optInt(String name, int fallback) {
        Object v = map.get(name);
        if (v instanceof Number) return ((Number) v).intValue();
        if (v != null) try { return Integer.parseInt(v.toString()); } catch (Exception ignored) {}
        return fallback;
    }

    public long optLong(String name) { return optLong(name, 0L); }
    public long optLong(String name, long fallback) {
        Object v = map.get(name);
        if (v instanceof Number) return ((Number) v).longValue();
        if (v != null) try { return Long.parseLong(v.toString()); } catch (Exception ignored) {}
        return fallback;
    }

    public boolean optBoolean(String name) { return optBoolean(name, false); }
    public boolean optBoolean(String name, boolean fallback) {
        Object v = map.get(name);
        if (v instanceof Boolean) return ((Boolean) v).booleanValue();
        if (v != null) return Boolean.parseBoolean(v.toString());
        return fallback;
    }

    public JSONObject optJSONObject(String name) {
        Object v = map.get(name);
        return v instanceof JSONObject ? (JSONObject) v : null;
    }

    public JSONArray optJSONArray(String name) {
        Object v = map.get(name);
        return v instanceof JSONArray ? (JSONArray) v : null;
    }

    public JSONObject remove(String name) { map.remove(name); return this; }

    @Override
    public String toString() { return map.toString(); }
}
