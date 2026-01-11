
package com.example.myapplication2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddEditStudentActivity extends AppCompatActivity {
    public static final String EXTRA_ID = "com.yourname.studentmanagement.EXTRA_ID";
    public static final String EXTRA_NAME = "com.yourname.studentmanagement.EXTRA_NAME";
    public static final String EXTRA_STUDENT_ID = "com.yourname.studentmanagement.EXTRA_STUDENT_ID";
    public static final String EXTRA_COURSE = "com.yourname.studentmanagement.EXTRA_COURSE";

    private EditText nameEditText, studentIdEditText, courseEditText;
    private Button saveButton, deleteButton;
    private StudentViewModel studentViewModel;
    private int studentId = -1; // Default for new student

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_student);

        nameEditText = findViewById(R.id.nameEditText);
        studentIdEditText = findViewById(R.id.studentIdEditText);
        courseEditText = findViewById(R.id.courseEditText);
        saveButton = findViewById(R.id.saveButton);
        deleteButton = findViewById(R.id.deleteButton);

        studentViewModel = new StudentViewModel(getApplication());

        // Check if we're editing an existing student
        Intent intent = getIntent();
        if (intent.hasExtra(EXTRA_ID)) {
            setTitle("Edit Student");
            studentId = intent.getIntExtra(EXTRA_ID, -1);
            nameEditText.setText(intent.getStringExtra(EXTRA_NAME));
            studentIdEditText.setText(intent.getStringExtra(EXTRA_STUDENT_ID));
            courseEditText.setText(intent.getStringExtra(EXTRA_COURSE));

            deleteButton.setVisibility(android.view.View.VISIBLE);
        } else {
            setTitle("Add Student");
            // Hide delete button when adding new student
            deleteButton.setVisibility(android.view.View.GONE);
        }

        saveButton.setOnClickListener(v -> saveStudent());
        deleteButton.setOnClickListener(v -> deleteStudent());
    }

    private void saveStudent() {
        String name = nameEditText.getText().toString().trim();
        String studentIdText = studentIdEditText.getText().toString().trim();
        String course = courseEditText.getText().toString().trim();

        if (name.isEmpty() || studentIdText.isEmpty() || course.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String currentDate = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());

        Student student = new Student(name, studentIdText, course, currentDate);

        if (studentId != -1) {
            // Updating existing student
            student.setId(studentId);
            studentViewModel.update(student);
            Toast.makeText(this, "Student updated", Toast.LENGTH_SHORT).show();
        } else {
            // Adding new student
            studentViewModel.insert(student);
            Toast.makeText(this, "Student added", Toast.LENGTH_SHORT).show();
        }

        finish();
    }

    private void deleteStudent() {
        if (studentId != -1) {
            // Create student object with ID to delete
            Student student = new Student("", "", "", "");
            student.setId(studentId);
            studentViewModel.delete(student);
            Toast.makeText(this, "Student deleted", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}