package com.example.unitrack;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "unitrack.db";
    private static final int DB_VERSION = 1;
    private static final String COLS =
            "id, title, subject, type, due_date, reminder, done";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE tasks (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, subject TEXT, type TEXT, " +
                "due_date TEXT, reminder INTEGER, done INTEGER DEFAULT 0)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS tasks");
        onCreate(db);
    }

    private ContentValues toValues(Task t) {
        ContentValues cv = new ContentValues();
        cv.put("title", t.title);
        cv.put("subject", t.subject);
        cv.put("type", t.type);
        cv.put("due_date", t.dueDate);
        cv.put("reminder", t.reminder);
        cv.put("done", t.done);
        return cv;
    }

    private Task fromCursor(Cursor c) {
        return new Task(c.getInt(0), c.getString(1), c.getString(2),
                c.getString(3), c.getString(4), c.getInt(5), c.getInt(6));
    }

    public long addTask(Task t) {
        return getWritableDatabase().insert("tasks", null, toValues(t));
    }

    public void updateTask(Task t) {
        getWritableDatabase().update("tasks", toValues(t), "id=?",
                new String[]{String.valueOf(t.id)});
    }

    public void setDone(int id, boolean done) {
        ContentValues cv = new ContentValues();
        cv.put("done", done ? 1 : 0);
        getWritableDatabase().update("tasks", cv, "id=?",
                new String[]{String.valueOf(id)});
    }

    public void deleteTask(int id) {
        getWritableDatabase().delete("tasks", "id=?",
                new String[]{String.valueOf(id)});
    }

    public Task getTask(int id) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT " + COLS + " FROM tasks WHERE id=?",
                new String[]{String.valueOf(id)});
        Task t = null;
        if (c.moveToFirst()) t = fromCursor(c);
        c.close();
        return t;
    }

    public List<Task> getTasks() {
        List<Task> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT " + COLS + " FROM tasks ORDER BY done ASC, due_date ASC", null);
        while (c.moveToNext()) list.add(fromCursor(c));
        c.close();
        return list;
    }
}