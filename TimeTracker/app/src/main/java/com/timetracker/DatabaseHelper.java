package com.timetracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "time_tracker.db";
    private static final int DB_VERSION = 1;

    private static final String TABLE = "time_entries";
    private static final String COL_ID = "id";
    private static final String COL_TIMESTAMP = "timestamp";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TIMESTAMP + " INTEGER NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    public void insertEntry() {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TIMESTAMP, System.currentTimeMillis());
        db.insert(TABLE, null, values);
        db.close();
    }

    /** Returns all timestamps for today in ascending order. */
    public List<Long> getTodayTimestamps() {
        List<Long> list = new ArrayList<>();
        long startOfDay = getStartOfDayMillis(System.currentTimeMillis());
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE, new String[]{COL_TIMESTAMP},
                COL_TIMESTAMP + " >= ?", new String[]{String.valueOf(startOfDay)},
                null, null, COL_TIMESTAMP + " ASC");
        while (cursor.moveToNext()) {
            list.add(cursor.getLong(0));
        }
        cursor.close();
        db.close();
        return list;
    }

    /** Returns rows of (dateLabel, count) grouped by calendar day, newest first. */
    public List<ReportRow> getDailyReport() {
        List<ReportRow> rows = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        // Group by date string derived from timestamp using strftime
        Cursor cursor = db.rawQuery(
                "SELECT strftime('%Y-%m-%d', datetime(timestamp/1000, 'unixepoch', 'localtime')) AS day, " +
                "COUNT(*) AS cnt " +
                "FROM " + TABLE + " " +
                "GROUP BY day " +
                "ORDER BY day DESC", null);
        while (cursor.moveToNext()) {
            rows.add(new ReportRow(cursor.getString(0), cursor.getInt(1)));
        }
        cursor.close();
        db.close();
        return rows;
    }

    private long getStartOfDayMillis(long millis) {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTimeInMillis(millis);
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        cal.set(java.util.Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    public static class ReportRow {
        public final String date;
        public final int count;

        public ReportRow(String date, int count) {
            this.date = date;
            this.count = count;
        }
    }
}
