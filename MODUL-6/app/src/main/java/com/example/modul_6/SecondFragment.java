package com.example.modul_6;

import android.database.SQLException;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class SecondFragment extends Fragment {
    public static final String ARG_NOTE_ID = "note_id";
    private NoteDatabase database;
    private long noteId;

    public SecondFragment() { super(R.layout.fragment_second); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        database = new NoteDatabase(requireContext());
        noteId = getArguments() == null ? -1 : getArguments().getLong(ARG_NOTE_ID, -1);
        TextInputEditText title = view.findViewById(R.id.etTitle);
        TextInputEditText body = view.findViewById(R.id.etBody);
        ((TextView) view.findViewById(R.id.formTitle)).setText(noteId == -1 ? R.string.add_title : R.string.edit_title);
        if (noteId != -1 && savedInstanceState == null) {
            try {
                NoteDatabase.Note note = database.get(noteId);
                if (note == null) {
                    Toast.makeText(requireContext(), R.string.note_missing, Toast.LENGTH_SHORT).show();
                    getParentFragmentManager().popBackStack();
                    return;
                }
                title.setText(note.title);
                body.setText(note.body);
            } catch (SQLException error) {
                Toast.makeText(requireContext(), R.string.database_error, Toast.LENGTH_LONG).show();
                getParentFragmentManager().popBackStack();
                return;
            }
        }
        // EditText ber-ID memulihkan draf secara otomatis setelah rotasi.
        view.findViewById(R.id.btnSave).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View clickedView) {
                String titleText = title.getText() == null ? "" : title.getText().toString().trim();
                String bodyText = body.getText() == null ? "" : body.getText().toString().trim();
                TextInputLayout titleLayout = view.findViewById(R.id.tilTitle);
                TextInputLayout bodyLayout = view.findViewById(R.id.tilBody);
                titleLayout.setError(null);
                bodyLayout.setError(null);
                if (titleText.isEmpty()) {
                    titleLayout.setError(getString(R.string.title_required));
                    title.requestFocus();
                    return;
                }
                if (bodyText.isEmpty()) {
                    bodyLayout.setError(getString(R.string.body_required));
                    body.requestFocus();
                    return;
                }
                clickedView.setEnabled(false);
                try {
                    if (database.save(noteId, titleText, bodyText)) {
                        Toast.makeText(requireContext(), R.string.saved, Toast.LENGTH_SHORT).show();
                        getParentFragmentManager().popBackStack();
                    } else {
                        clickedView.setEnabled(true);
                        Toast.makeText(requireContext(), R.string.note_missing, Toast.LENGTH_LONG).show();
                    }
                } catch (SQLException error) {
                    clickedView.setEnabled(true);
                    Toast.makeText(requireContext(), R.string.database_error, Toast.LENGTH_LONG).show();
                }
            }
        });
        view.findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View clickedView) {
                getParentFragmentManager().popBackStack();
            }
        });
    }

    @Override public void onDestroyView() {
        database.close();
        database = null;
        super.onDestroyView();
    }
}
