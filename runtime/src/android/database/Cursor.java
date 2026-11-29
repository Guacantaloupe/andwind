package android.database;

public interface Cursor {
    int getCount();
    int getPosition();
    boolean moveToPosition(int position);
    boolean moveToFirst();
    boolean moveToNext();
    boolean moveToPrevious();
    boolean moveToLast();
    int getColumnIndex(String columnName);
    String getColumnName(int columnIndex);
    String[] getColumnNames();
    String getString(int columnIndex);
    short getShort(int columnIndex);
    int getInt(int columnIndex);
    long getLong(int columnIndex);
    float getFloat(int columnIndex);
    double getDouble(int columnIndex);
    int getType(int columnIndex);
    boolean isNull(int columnIndex);
    void close();
    boolean isClosed();
}
