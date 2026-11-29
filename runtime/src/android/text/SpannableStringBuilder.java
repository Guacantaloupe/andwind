package android.text;

public class SpannableStringBuilder implements CharSequence, GetChars, Spannable, Editable {
    private final StringBuilder sb = new StringBuilder();
    public SpannableStringBuilder() {}
    public SpannableStringBuilder(CharSequence text) { if (text != null) sb.append(text); }
    @Override public int length() { return sb.length(); }
    @Override public char charAt(int index) { return sb.charAt(index); }
    @Override public CharSequence subSequence(int start, int end) { return sb.subSequence(start, end); }
    @Override public String toString() { return sb.toString(); }
    @Override public void getChars(int start, int end, char[] dest, int destoff) { sb.getChars(start, end, dest, destoff); }
    @Override public Editable replace(int st, int en, CharSequence text, int start, int end) { sb.replace(st, en, text.subSequence(start, end).toString()); return this; }
    @Override public Editable replace(int st, int en, CharSequence text) { sb.replace(st, en, text == null ? "" : text.toString()); return this; }
    @Override public Editable insert(int where, CharSequence text, int start, int end) { sb.insert(where, text.subSequence(start, end).toString()); return this; }
    @Override public Editable insert(int where, CharSequence text) { sb.insert(where, text); return this; }
    @Override public Editable delete(int st, int en) { sb.delete(st, en); return this; }
    @Override public Editable append(CharSequence text) { sb.append(text); return this; }
    @Override public Editable append(CharSequence text, int start, int end) { sb.append(text.subSequence(start, end)); return this; }
    @Override public Editable append(char text) { sb.append(text); return this; }
    @Override public void clear() { sb.setLength(0); }
    @Override public void clearSpans() {}
    @Override public void setFilters(InputFilter[] filters) {}
    @Override public InputFilter[] getFilters() { return new InputFilter[0]; }
    @Override public void setSpan(Object what, int start, int end, int flags) {}
    @Override public void removeSpan(Object what) {}
    @Override public <T> T[] getSpans(int start, int end, Class<T> type) { return null; }
    @Override public int getSpanStart(Object tag) { return 0; }
    @Override public int getSpanEnd(Object tag) { return 0; }
    @Override public int getSpanFlags(Object tag) { return 0; }
    @Override public int nextSpanTransition(int start, int limit, Class type) { return limit; }
}
