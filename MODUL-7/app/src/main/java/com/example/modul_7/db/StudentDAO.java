package com.example.modul_7.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.modul_7.model.Student;

import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    private final MyDatabaseHelper dbHelper;

    public StudentDAO(Context context) {
        this.dbHelper = new MyDatabaseHelper(context);
    }

    public long insertStudent(String name, int age) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(MyDatabaseHelper.COLUMN_NAME, name);
        values.put(MyDatabaseHelper.COLUMN_AGE, age);
        return db.insert(MyDatabaseHelper.TABLE_NAME, null, values);
    }

    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                MyDatabaseHelper.TABLE_NAME,
                null,
                null,
                null,
                null,
                null,
                null
        );

        while (cursor.moveToNext()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(MyDatabaseHelper.COLUMN_ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(MyDatabaseHelper.COLUMN_NAME));
            int age = cursor.getInt(cursor.getColumnIndexOrThrow(MyDatabaseHelper.COLUMN_AGE));
            students.add(new Student(id, name, age));
        }
        cursor.close();
        return students;
    }

    public int updateStudent(int id, String name, int age) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(MyDatabaseHelper.COLUMN_NAME, name);
        values.put(MyDatabaseHelper.COLUMN_AGE, age);
        return db.update(
                MyDatabaseHelper.TABLE_NAME,
                values,
                MyDatabaseHelper.COLUMN_ID + "=?",
                new String[]{String.valueOf(id)}
        );
    }

    public int deleteStudent(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(
                MyDatabaseHelper.TABLE_NAME,
                MyDatabaseHelper.COLUMN_ID + "=?",
                new String[]{String.valueOf(id)}
        );
    }
}

