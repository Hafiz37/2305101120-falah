package com.example.modul_6;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

// Penyimpanan lokal: data tetap ada setelah aplikasi ditutup.
public class NoteDatabase extends SQLiteOpenHelper {
    public static class Note {
        public final long id;
        public final String title, body;
        Note(long id, String title, String body) {
            this.id = id;
            this.title = title;
            this.body = body;
        }
    }

    public NoteDatabase(Context context) {
        this(context, "notes.db");
    }

    NoteDatabase(Context context, String databaseName) {
        super(context.getApplicationContext(), databaseName, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE notes (_id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, body TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Versi awal; tambahkan migrasi non-destruktif saat skema berubah.
    }

    public List<Note> getAll() {
        List<Note> notes = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query("notes", null, null, null, null, null, "_id DESC")) {
            while (cursor.moveToNext()) notes.add(read(cursor));
        }
        return notes;
    }

    public Note get(long id) {
        try (Cursor cursor = getReadableDatabase().query("notes", null, "_id = ?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            return cursor.moveToFirst() ? read(cursor) : null;
        }
    }

    private Note read(Cursor cursor) {
        return new Note(cursor.getLong(cursor.getColumnIndexOrThrow("_id")),
                cursor.getString(cursor.getColumnIndexOrThrow("title")),
                cursor.getString(cursor.getColumnIndexOrThrow("body")));
    }

    public boolean save(long id, String title, String body) {
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("body", body);
        if (id == -1) return getWritableDatabase().insertOrThrow("notes", null, values) != -1;
        return getWritableDatabase().update("notes", values, "_id = ?",
                new String[]{String.valueOf(id)}) == 1;
    }

    public boolean delete(long id) {
        return getWritableDatabase().delete("notes", "_id = ?",
                new String[]{String.valueOf(id)}) == 1;
    }
}
