package com.example.modul_7;

import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.modul_7.adapter.StudentAdapter;
import com.example.modul_7.model.Student;
import com.example.modul_7.room.AppDatabase;
import com.example.modul_7.room.StudentEntity;
import com.example.modul_7.room.StudentRoomDao;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private StudentRoomDao studentDao;
    private StudentAdapter adapter;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        studentDao = AppDatabase.getInstance(this).studentDao();

        EditText etNama = findViewById(R.id.etNama);
        EditText etUsia = findViewById(R.id.etUsia);
        Button btnSimpan = findViewById(R.id.btnSimpan);
        RecyclerView recyclerView = findViewById(R.id.recyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StudentAdapter(
                new ArrayList<>(),
                this::showEditDialog,
                this::confirmDelete
        );
        recyclerView.setAdapter(adapter);

        loadStudents();

        btnSimpan.setOnClickListener(v -> {
            String nama = etNama.getText().toString().trim();
            int usia = parseAge(etUsia.getText().toString().trim());

            if (!nama.isEmpty()) {
                executor.execute(() -> {
                    studentDao.insert(new StudentEntity(nama, usia));
                    List<Student> updated = mapEntities(studentDao.getAll());
                    runOnUiThread(() -> {
                        etNama.getText().clear();
                        etUsia.getText().clear();
                        adapter.updateData(updated);
                        Toast.makeText(this, "Data tersimpan", Toast.LENGTH_SHORT).show();
                    });
                });
            } else {
                Toast.makeText(this, "Nama tidak boleh kosong", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadStudents() {
        executor.execute(() -> {
            List<Student> students = mapEntities(studentDao.getAll());
            runOnUiThread(() -> adapter.updateData(students));
        });
    }

    private List<Student> mapEntities(List<StudentEntity> entities) {
        List<Student> students = new ArrayList<>();
        for (StudentEntity entity : entities) {
            students.add(new Student(entity.id, entity.name, entity.age));
        }
        return students;
    }

    private int parseAge(String raw) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void showEditDialog(Student student) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        EditText etNama = new EditText(this);
        etNama.setText(student.getName());
        etNama.setHint("Nama");

        EditText etUsia = new EditText(this);
        etUsia.setText(String.valueOf(student.getAge()));
        etUsia.setHint("Usia");
        etUsia.setInputType(InputType.TYPE_CLASS_NUMBER);

        layout.addView(etNama);
        layout.addView(etUsia);

        new AlertDialog.Builder(this)
                .setTitle("Edit Mahasiswa")
                .setView(layout)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String namaBaru = etNama.getText().toString().trim();
                    int usiaBaru = parseAge(etUsia.getText().toString().trim());
                    if (!namaBaru.isEmpty()) {
                        executor.execute(() -> {
                            StudentEntity entity = new StudentEntity(namaBaru, usiaBaru);
                            entity.id = student.getId();
                            studentDao.update(entity);
                            List<Student> updated = mapEntities(studentDao.getAll());
                            runOnUiThread(() -> {
                                adapter.updateData(updated);
                                Toast.makeText(this, "Data diperbarui", Toast.LENGTH_SHORT).show();
                            });
                        });
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void confirmDelete(Student student) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Mahasiswa")
                .setMessage("Yakin ingin menghapus " + student.getName() + "?")
                .setPositiveButton("Ya", (dialog, which) -> executor.execute(() -> {
                    StudentEntity entity = new StudentEntity(student.getName(), student.getAge());
                    entity.id = student.getId();
                    studentDao.delete(entity);
                    List<Student> updated = mapEntities(studentDao.getAll());
                    runOnUiThread(() -> {
                        adapter.updateData(updated);
                        Toast.makeText(this, "Data dihapus", Toast.LENGTH_SHORT).show();
                    });
                }))
                .setNegativeButton("Batal", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
