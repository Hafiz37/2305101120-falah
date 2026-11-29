package com.example.modul_7.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.modul_7.R;
import com.example.modul_7.model.Student;

import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    public interface OnEditListener {
        void onEdit(Student student);
    }

    public interface OnDeleteListener {
        void onDelete(Student student);
    }

    private final List<Student> students;
    private final OnEditListener onEdit;
    private final OnDeleteListener onDelete;

    public StudentAdapter(List<Student> students, OnEditListener onEdit, OnDeleteListener onDelete) {
        this.students = students;
        this.onEdit = onEdit;
        this.onDelete = onDelete;
    }

    public static class StudentViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView tvAge;
        final Button btnEdit;
        final Button btnDelete;

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvAge = itemView.findViewById(R.id.tvAge);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = students.get(position);
        holder.tvName.setText(student.getName());
        holder.tvAge.setText("Umur: " + student.getAge());
        holder.btnEdit.setOnClickListener(v -> onEdit.onEdit(student));
        holder.btnDelete.setOnClickListener(v -> onDelete.onDelete(student));
    }

    @Override
    public int getItemCount() {
        return students.size();
    }

    public void updateData(List<Student> newData) {
        students.clear();
        students.addAll(newData);
        notifyDataSetChanged();
    }
}

