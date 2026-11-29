package com.example.modul_6;

import android.content.Context;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class NoteDatabaseTest {
    private Context context;
    private NoteDatabase database;

    @Before public void setUp() {
        // Database uji bernama terpisah; tidak menyentuh notes.db pengguna.
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        context.deleteDatabase("notes_instrumentation_test.db");
        database = new NoteDatabase(context, "notes_instrumentation_test.db");
    }

    @After public void tearDown() {
        database.close();
        context.deleteDatabase("notes_instrumentation_test.db");
    }

    @Test public void crudPersistsAndOnlyChangesSelectedNote() {
        assertTrue(database.getAll().isEmpty());
        assertTrue(database.save(-1, "Ide pertama", "Isi catatan pertama"));
        long firstId = database.getAll().get(0).id;
        assertTrue(database.save(-1, "Ide kedua", "Isi catatan kedua"));
        long secondId = database.getAll().get(0).id;
        assertTrue(database.save(firstId, "Judul diubah", "Isi diperbarui"));
        database.close();
        database = new NoteDatabase(context, "notes_instrumentation_test.db");
        assertEquals(2, database.getAll().size());
        assertEquals("Judul diubah", database.get(firstId).title);
        assertEquals("Isi diperbarui", database.get(firstId).body);
        assertEquals("Ide kedua", database.get(secondId).title);
        assertTrue(database.delete(firstId));
        assertNull(database.get(firstId));
        assertEquals(1, database.getAll().size());
        assertFalse(database.save(firstId, "Tidak boleh dibuat ulang", "Isi"));
        assertFalse(database.delete(firstId));
        assertEquals(secondId, database.getAll().get(0).id);
    }
}
