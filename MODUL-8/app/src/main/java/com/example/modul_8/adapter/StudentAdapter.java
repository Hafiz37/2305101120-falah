package com.example.modul_8.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.modul_8.R;
import com.example.modul_8.model.Student;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.Holder> {
    public interface Action { void onClick(Student student); }
    private final List<Student> students = new ArrayList<>();
    private final Action edit, delete;
    private boolean enabled = true;
    public StudentAdapter(Action edit, Action delete) { this.edit = edit; this.delete = delete; }
    public void updateData(List<Student> data) {
        int previousSize = students.size();
        students.clear();
        notifyItemRangeRemoved(0, previousSize);
        students.addAll(data);
        notifyItemRangeInserted(0, students.size());
    }
    public void setEnabled(boolean value) { enabled = value; notifyItemRangeChanged(0, students.size()); }
    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student, parent, false));
    }
    @Override public void onBindViewHolder(@NonNull Holder holder, int position) {
        Student student = students.get(position);
        holder.name.setText(student.getName());
        holder.nim.setText(holder.itemView.getContext().getString(R.string.nim_label, student.getNim()));
        holder.meta.setText(holder.itemView.getContext().getString(R.string.student_meta, student.getProdi(), student.getAge()));
        String[] parts = student.getName().trim().split("\\s+");
        String initials = parts[0].substring(0, 1);
        if (parts.length > 1) initials += parts[parts.length - 1].substring(0, 1);
        holder.avatar.setText(initials.toUpperCase(Locale.ROOT));
        holder.edit.setEnabled(enabled); holder.delete.setEnabled(enabled);
        holder.edit.setOnClickListener(v -> edit.onClick(student));
        holder.delete.setOnClickListener(v -> delete.onClick(student));
    }
    @Override public int getItemCount() { return students.size(); }
    static class Holder extends RecyclerView.ViewHolder {
        final TextView name, nim, meta, avatar;
        final View edit, delete;
        Holder(View view) {
            super(view);
            name = view.findViewById(R.id.tvName); nim = view.findViewById(R.id.tvNim);
            meta = view.findViewById(R.id.tvMeta); avatar = view.findViewById(R.id.tvAvatar);
            edit = view.findViewById(R.id.btnEdit); delete = view.findViewById(R.id.btnDelete);
        }
    }
}
