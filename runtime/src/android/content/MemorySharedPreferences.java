package android.content;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class MemorySharedPreferences implements SharedPreferences {
    private final Map<String, Object> data = new ConcurrentHashMap<>();

    @Override
    public Map<String, ?> getAll() {
        return Collections.unmodifiableMap(data);
    }

    @Override
    public String getString(String key, String defValue) {
        Object v = data.get(key);
        return v instanceof String ? (String) v : defValue;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Set<String> getStringSet(String key, Set<String> defValues) {
        Object v = data.get(key);
        return v instanceof Set ? (Set<String>) v : defValues;
    }

    @Override
    public int getInt(String key, int defValue) {
        Object v = data.get(key);
        return v instanceof Number ? ((Number) v).intValue() : defValue;
    }

    @Override
    public long getLong(String key, long defValue) {
        Object v = data.get(key);
        return v instanceof Number ? ((Number) v).longValue() : defValue;
    }

    @Override
    public float getFloat(String key, float defValue) {
        Object v = data.get(key);
        return v instanceof Number ? ((Number) v).floatValue() : defValue;
    }

    @Override
    public boolean getBoolean(String key, boolean defValue) {
        Object v = data.get(key);
        return v instanceof Boolean ? (Boolean) v : defValue;
    }

    @Override
    public boolean contains(String key) {
        return data.containsKey(key);
    }

    @Override
    public Editor edit() {
        return new EditorImpl();
    }

    private final class EditorImpl implements Editor {
        private final Map<String, Object> pending = new ConcurrentHashMap<>();
        private final Set<String> removes = new HashSet<>();
        private boolean clear;

        @Override
        public Editor putString(String key, String value) {
            pending.put(key, value);
            return this;
        }

        @Override
        public Editor putStringSet(String key, Set<String> values) {
            pending.put(key, new HashSet<>(values));
            return this;
        }

        @Override
        public Editor putInt(String key, int value) {
            pending.put(key, value);
            return this;
        }

        @Override
        public Editor putLong(String key, long value) {
            pending.put(key, value);
            return this;
        }

        @Override
        public Editor putFloat(String key, float value) {
            pending.put(key, value);
            return this;
        }

        @Override
        public Editor putBoolean(String key, boolean value) {
            pending.put(key, value);
            return this;
        }

        @Override
        public Editor remove(String key) {
            removes.add(key);
            return this;
        }

        @Override
        public Editor clear() {
            clear = true;
            return this;
        }

        @Override
        public boolean commit() {
            applyInternal();
            return true;
        }

        @Override
        public void apply() {
            applyInternal();
        }

        private void applyInternal() {
            if (clear) {
                data.clear();
            }
            for (String k : removes) {
                data.remove(k);
            }
            data.putAll(pending);
            pending.clear();
            removes.clear();
            clear = false;
        }
    }
}
