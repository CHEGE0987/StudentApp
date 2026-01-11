package com.example.myapplication2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {
    private List<Student> studentList = new ArrayList<>();
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Student student);
        void onItemLongClick(Student student);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.student_item, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student currentStudent = studentList.get(position);

        // Set data to views
        holder.nameTextView.setText(currentStudent.getName());
        holder.idTextView.setText("ID: " + currentStudent.getStudentId());
        holder.courseTextView.setText("Course: " + currentStudent.getCourse());
        holder.dateTextView.setText("Enrolled: " + currentStudent.getEnrollmentDate());

        // Click listener for edit
        holder.cardView.setOnClickListener(v -> {
            if (listener != null && position != RecyclerView.NO_POSITION) {
                listener.onItemClick(studentList.get(position));
            }
        });

        // Long click listener for delete
        holder.cardView.setOnLongClickListener(v -> {
            if (listener != null && position != RecyclerView.NO_POSITION) {
                listener.onItemLongClick(studentList.get(position));
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    public void setStudents(List<Student> students) {
        this.studentList = students;
        notifyDataSetChanged();
    }

    public Student getStudentAt(int position) {
        return studentList.get(position);
    }

    static class StudentViewHolder extends RecyclerView.ViewHolder {
        private CardView cardView;
        private TextView nameTextView;
        private TextView idTextView;
        private TextView courseTextView;
        private TextView dateTextView;

        public StudentViewHolder(@NonNull View itemView)
        {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            nameTextView = itemView.findViewById(R.id.nameTextView);
            idTextView = itemView.findViewById(R.id.idTextView);
            courseTextView = itemView.findViewById(R.id.courseTextView);
            dateTextView = itemView.findViewById(R.id.dateTextView);
        }
    }
}