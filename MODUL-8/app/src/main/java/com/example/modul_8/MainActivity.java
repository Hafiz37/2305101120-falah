package com.example.modul_8;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.modul_8.adapter.StudentAdapter;
import com.example.modul_8.model.ApiResponse;
import com.example.modul_8.model.Student;
import com.example.modul_8.model.StudentRequest;
import com.example.modul_8.network.ApiClient;
import com.example.modul_8.network.ApiService;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import org.json.JSONObject;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private ApiService api;
    private StudentAdapter adapter;
    private Call<ApiResponse> activeCall;
    private TextView status, count;
    private View progress, add, fetch, empty;
    private AlertDialog formDialog;
    private View form;
    private String editingId;
    private boolean busy;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        api = ApiClient.create();
        status = findViewById(R.id.tvStatus); count = findViewById(R.id.tvCount);
        progress = findViewById(R.id.progress); add = findViewById(R.id.btnAdd);
        fetch = findViewById(R.id.btnFetch); empty = findViewById(R.id.emptyState);
        RecyclerView list = findViewById(R.id.recyclerView);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StudentAdapter(student -> showForm(student, null), this::confirmDelete);
        list.setAdapter(adapter);
        add.setOnClickListener(v -> showForm(null, null));
        fetch.setOnClickListener(v -> request(api.getData(), false));
        if (state != null && state.getBoolean("formOpen")) showForm(null, state);
        request(api.getData(), false);
    }

    private void setBusy(boolean value) {
        busy = value;
        progress.setVisibility(value ? View.VISIBLE : View.INVISIBLE);
        add.setEnabled(!value); fetch.setEnabled(!value); adapter.setEnabled(!value);
        if (value) status.setText(R.string.loading);
        if (formDialog != null && formDialog.isShowing()) {
            formDialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(!value);
            formDialog.getButton(AlertDialog.BUTTON_NEGATIVE).setEnabled(!value);
            formDialog.setCancelable(!value);
            for (int id : new int[]{R.id.etName, R.id.etNim, R.id.etProdi, R.id.etAge}) form.findViewById(id).setEnabled(!value);
        }
    }

    private void request(Call<ApiResponse> call, boolean closeForm) {
        activeCall = call;
        setBusy(true);
        call.enqueue(new Callback<ApiResponse>() {
            @Override public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (isDestroyed() || call.isCanceled()) return;
                setBusy(false);
                ApiResponse body = response.body();
                if (response.isSuccessful() && body != null && body.getData() != null) {
                    adapter.updateData(body.getData());
                    count.setText(getString(R.string.count, body.getData().size()));
                    empty.setVisibility(body.getData().isEmpty() ? View.VISIBLE : View.GONE);
                    ((TextView) findViewById(R.id.emptyTitle)).setText(R.string.empty_title);
                    ((TextView) findViewById(R.id.emptyBody)).setText(R.string.empty_body);
                    status.setText(R.string.connected);
                    status.setTextColor(getColor(R.color.primary));
                    if (closeForm && formDialog != null) formDialog.dismiss();
                    if (body.getMessage() != null) Snackbar.make(findViewById(R.id.main), body.getMessage(), Snackbar.LENGTH_SHORT).show();
                } else {
                    String message = getString(response.isSuccessful() ? R.string.invalid_response : R.string.http_error, response.code());
                    try {
                        if (response.errorBody() != null) message = new JSONObject(response.errorBody().string()).optString("message", message);
                    } catch (Exception ignored) { /* Gunakan pesan HTTP jika body bukan JSON. */ }
                    showError(message);
                }
            }
            @Override public void onFailure(Call<ApiResponse> call, Throwable error) {
                if (isDestroyed() || call.isCanceled()) return;
                setBusy(false);
                showError(getString(R.string.network_error));
            }
        });
    }

    private void showError(String message) {
        status.setText(message);
        status.setTextColor(getColor(R.color.danger));
        if (formDialog != null && formDialog.isShowing()) {
            TextView error = form.findViewById(R.id.formError);
            error.setText(message); error.setVisibility(View.VISIBLE);
        } else Snackbar.make(findViewById(R.id.main), message, Snackbar.LENGTH_LONG).show();
    }

    private String text(int id) { return ((EditText) form.findViewById(id)).getText().toString().trim(); }
    private void showForm(Student student, Bundle draft) {
        editingId = draft != null ? draft.getString("editingId") : student == null ? null : student.getId();
        form = getLayoutInflater().inflate(R.layout.dialog_student, new android.widget.FrameLayout(this), false);
        int[] ids = {R.id.etName, R.id.etNim, R.id.etProdi, R.id.etAge};
        String[] values = student == null ? new String[]{"", "", "", ""} :
                new String[]{student.getName(), student.getNim(), student.getProdi(), String.valueOf(student.getAge())};
        for (int i = 0; i < ids.length; i++) ((EditText) form.findViewById(ids[i])).setText(draft == null ? values[i] : draft.getString("draft" + i, ""));
        formDialog = new MaterialAlertDialogBuilder(this)
                .setTitle(editingId == null ? R.string.add_student : R.string.edit_title).setView(form)
                .setPositiveButton(editingId == null ? R.string.send : R.string.save, null)
                .setNegativeButton(R.string.cancel, null).create();
        formDialog.setOnShowListener(dialog -> {
            formDialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> submitForm());
            setBusy(busy);
        });
        formDialog.show();
    }

    private void submitForm() {
        String name = text(R.id.etName), nim = text(R.id.etNim), prodi = text(R.id.etProdi);
        int age;
        try { age = Integer.parseInt(text(R.id.etAge)); } catch (NumberFormatException e) { age = 0; }
        boolean valid = true;
        valid &= validate(R.id.inputName, !name.isEmpty() && name.length() <= 100, R.string.required);
        valid &= validate(R.id.inputNim, nim.matches("\\d{5,20}"), R.string.invalid_nim);
        valid &= validate(R.id.inputProdi, !prodi.isEmpty() && prodi.length() <= 100, R.string.required);
        valid &= validate(R.id.inputAge, age >= 1 && age <= 120, R.string.invalid_age);
        if (!valid) return;
        form.findViewById(R.id.formError).setVisibility(View.GONE);
        StudentRequest body = new StudentRequest(name, nim, prodi, age);
        request(editingId == null ? api.sendData(body) : api.updateData(editingId, body), true);
    }
    private boolean validate(int id, boolean valid, int error) {
        ((TextInputLayout) form.findViewById(id)).setError(valid ? null : getString(error));
        return valid;
    }
    private void confirmDelete(Student student) {
        new MaterialAlertDialogBuilder(this).setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, student.getName()))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> request(api.deleteData(student.getId()), false)).show();
    }
    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        if (formDialog != null && formDialog.isShowing()) {
            state.putBoolean("formOpen", true); state.putString("editingId", editingId);
            int[] ids = {R.id.etName, R.id.etNim, R.id.etProdi, R.id.etAge};
            for (int i = 0; i < ids.length; i++) state.putString("draft" + i, text(ids[i]));
        }
    }
    @Override protected void onDestroy() {
        if (activeCall != null) activeCall.cancel();
        if (formDialog != null) formDialog.dismiss();
        super.onDestroy();
    }
}
