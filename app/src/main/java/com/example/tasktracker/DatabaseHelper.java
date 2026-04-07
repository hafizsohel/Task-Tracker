package com.example.tasktracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import androidx.annotation.Nullable;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String TAG = "DatabaseHelper";
    public DatabaseHelper(@Nullable Context context) {
        super(context, "task_database", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("create table Task(id INTEGER primary key autoincrement,name TEXT,due_date TEXT,priority TEXT)");
        db.execSQL("CREATE TABLE Priority (" + "id INTEGER PRIMARY KEY AUTOINCREMENT, " + "name TEXT)");

        // Hardcoded insert
        db.execSQL("INSERT INTO Priority (name) VALUES ('High')");
        db.execSQL("INSERT INTO Priority (name) VALUES ('Medium')");
        db.execSQL("INSERT INTO Priority (name) VALUES ('Low')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int i, int i1) {
        db.execSQL("drop table if exists Task");
        db.execSQL("drop table if exists Priority");
    }
//==========================================
    public void insertTask(String name, String due_date, String priority) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("name", name);
        contentValues.put("due_date", due_date);
        contentValues.put("priority", priority);

        db.insert("Task", null, contentValues);
    }
//================================================
    public ArrayList<String> getAllPriorites() {

        ArrayList<String> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT name FROM Priority", null);
        if (cursor.moveToFirst()) {
            do {
                list.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }
    //=================================================

    public void editTask(String id, String name){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValue = new ContentValues();
        contentValue.put("name",name);

        db.update("Task",contentValue,"id=?", new String[]{id});
    }
//===========================================================
    public void deleteTask(String id){
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM Task WHERE id = " +id);
    }
//============================================================
    public Cursor getAllTasks() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("select * from Task", null);
        return cursor;
    }
}
