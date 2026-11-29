package android.text;

public interface Spanned extends CharSequence {
    int SPAN_EXCLUSIVE_EXCLUSIVE = 0;
    int SPAN_EXCLUSIVE_INCLUSIVE = 1;
    int SPAN_INCLUSIVE_EXCLUSIVE = 2;
    int SPAN_INCLUSIVE_INCLUSIVE = 3;
    <T> T[] getSpans(int start, int end, Class<T> type);
    int getSpanStart(Object tag);
    int getSpanEnd(Object tag);
    int getSpanFlags(Object tag);
    int nextSpanTransition(int start, int limit, Class type);
}
