package com.example.myapplication2;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

// IMPORTANT: Add these imports for SearchView
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private StudentViewModel studentViewModel;
    private StudentAdapter adapter; // Make adapter a class variable so we can access it in search method

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        TextView studentCountTextView = findViewById(R.id.studentCountTextView);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        // Initialize adapter
        adapter = new StudentAdapter(); // Remove 'final' since it's now a class variable
        recyclerView.setAdapter(adapter);

        // ================================================
        // STEP 1: GET VIEWMODEL AND OBSERVE STUDENTS
        // ================================================
        studentViewModel = new ViewModelProvider(this).get(StudentViewModel.class);

        // Observe student list changes
        studentViewModel.getAllStudents().observe(this, new Observer<List<Student>>() {
            @Override
            public void onChanged(List<Student> students) {
                // Update RecyclerView
                adapter.setStudents(students);

                // Update student count
                studentCountTextView.setText("Total Students: " + students.size());
            }
        });

        // ================================================
        // STEP 2: SETUP SEARCH FUNCTIONALITY
        // Put this code RIGHT HERE after setting up the adapter
        // ================================================
        SearchView searchView = findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                // When user presses search/enter key
                filterStudents(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // When user types (real-time search)
                filterStudents(newText);
                return false;
            }
        });

        // ================================================
        // STEP 3: SETUP CLICK LISTENERS FOR STUDENT ITEMS
        // Put this AFTER search setup
        // ================================================
        adapter.setOnItemClickListener(new StudentAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Student student) {
                // Edit student - open AddEditStudentActivity with student data
                Intent intent = new Intent(MainActivity.this, AddEditStudentActivity.class);
                intent.putExtra(AddEditStudentActivity.EXTRA_ID, student.getId());
                intent.putExtra(AddEditStudentActivity.EXTRA_NAME, student.getName());
                intent.putExtra(AddEditStudentActivity.EXTRA_STUDENT_ID, student.getStudentId());
                intent.putExtra(AddEditStudentActivity.EXTRA_COURSE, student.getCourse());
                startActivity(intent);
            }

            @Override
            public void onItemLongClick(Student student) {
                // Delete student - show confirmation dialog
                showDeleteConfirmationDialog(student);
            }
        });

        // ================================================
        // STEP 4: SETUP BUTTON CLICK LISTENERS
        // Put this at the end of onCreate()
        // ================================================
        // Add button
        Button addButton = findViewById(R.id.addButton);
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Open AddEditStudentActivity for adding new student
                Intent intent = new Intent(MainActivity.this, AddEditStudentActivity.class);
                startActivity(intent);
            }
        });

        // Delete all button
        Button deleteAllButton = findViewById(R.id.deleteAllButton);
        deleteAllButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDeleteAllConfirmationDialog();
            }
        });
    }

    // ================================================
    // STEP 5: ADD THE filterStudents() METHOD
    // Put this method RIGHT AFTER onCreate() method
    // ================================================
    private void filterStudents(String query) {
        if (query.isEmpty()) {
            // Show all students when search is empty
            studentViewModel.getAllStudents().observe(this, new Observer<List<Student>>() {
                @Override
                public void onChanged(List<Student> students) {
                    adapter.setStudents(students);
                }
            });
        } else {
            // Filter students locally (simpler approach)
            studentViewModel.getAllStudents().observe(this, new Observer<List<Student>>() {
                @Override
                public void onChanged(List<Student> students) {
                    List<Student> filteredList = new ArrayList<>();
                    String lowercaseQuery = query.toLowerCase();

                    for (Student student : students) {
                        // Check if any field contains the search query
                        if (student.getName().toLowerCase().contains(lowercaseQuery) ||
                                student.getStudentId().toLowerCase().contains(lowercaseQuery) ||
                                student.getCourse().toLowerCase().contains(lowercaseQuery)) {
                            filteredList.add(student);
                        }
                    }
                    adapter.setStudents(filteredList);
                }
            });
        }
    }

    // ================================================
    // STEP 6: DIALOG METHODS (keep these as they are)
    // ================================================
    private void showDeleteConfirmationDialog(final Student student) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Student")
                .setMessage("Are you sure you want to delete " + student.getName() + "?")
                .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        studentViewModel.delete(student);
                    }
                })
                .setNegativeButton("Cancel", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void showDeleteAllConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Delete All Students")
                .setMessage("Are you sure you want to delete ALL students? This cannot be undone.")
                .setPositiveButton("Delete All", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        studentViewModel.deleteAll();
                    }
                })
                .setNegativeButton("Cancel", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }
}