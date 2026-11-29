package com.example.modul_6;

import android.database.SQLException;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.List;

public class FirstFragment extends Fragment {
    private NoteDatabase database;
    private boolean navigating;

    public FirstFragment() { super(R.layout.fragment_first); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        database = new NoteDatabase(requireContext());
        navigating = false;
        view.findViewById(R.id.btnToSecond).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View clickedView) { openForm(-1); }
        });
        showNotes(view);
    }

    private void openForm(long id) {
        if (navigating) return;
        navigating = true;
        Bundle arguments = new Bundle();
        arguments.putLong(SecondFragment.ARG_NOTE_ID, id);
        // Pola modul: replace fragment secara terprogram dan simpan back stack.
        getParentFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .setTransition(androidx.fragment.app.FragmentTransaction.TRANSIT_FRAGMENT_FADE)
                .replace(R.id.fragment_container_view, SecondFragment.class, arguments)
                .addToBackStack("form_catatan")
                .commit();
    }

    private void showNotes(View view) {
        try {
            List<NoteDatabase.Note> notes = database.getAll();
            LinearLayout list = view.findViewById(R.id.noteList);
            list.removeAllViews();
            view.findViewById(R.id.emptyState).setVisibility(notes.isEmpty() ? View.VISIBLE : View.GONE);
            ((TextView) view.findViewById(R.id.noteCount)).setText(getString(R.string.note_count, notes.size()));
            for (NoteDatabase.Note note : notes) {
                View card = getLayoutInflater().inflate(R.layout.item_note, list, false);
                ((TextView) card.findViewById(R.id.noteTitle)).setText(note.title);
                ((TextView) card.findViewById(R.id.noteBody)).setText(note.body);
                card.findViewById(R.id.btnEdit).setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View clickedView) { openForm(note.id); }
                });
                card.findViewById(R.id.btnDelete).setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View clickedView) { confirmDelete(note); }
                });
                list.addView(card);
            }
        } catch (SQLException error) {
            Toast.makeText(requireContext(), R.string.database_error, Toast.LENGTH_LONG).show();
        }
    }

    private void confirmDelete(NoteDatabase.Note note) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, note.title))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    if (getView() == null) return;
                    try {
                        boolean deleted = database.delete(note.id);
                        Toast.makeText(requireContext(), deleted ? R.string.deleted : R.string.note_missing, Toast.LENGTH_SHORT).show();
                        showNotes(requireView());
                    } catch (SQLException error) {
                        Toast.makeText(requireContext(), R.string.database_error, Toast.LENGTH_LONG).show();
                    }
                }).show();
    }

    @Override public void onDestroyView() {
        database.close();
        database = null;
        super.onDestroyView();
    }
}
