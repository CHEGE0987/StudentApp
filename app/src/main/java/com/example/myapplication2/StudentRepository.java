package com.example.myapplication2;

import android.app.Application;
import androidx.lifecycle.LiveData;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class StudentRepository {
    private StudentDao studentDao;
    private LiveData<List<Student>> allStudents;
    private ExecutorService executor;

    public StudentRepository(Application application) {
        StudentDatabase database = StudentDatabase.getInstance(application);
        studentDao = database.studentDao();
        allStudents = studentDao.getAllStudents();
        executor = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<Student>> getAllStudents() {
        return allStudents;
    }

    public void insert(Student student) {
        executor.execute(() -> studentDao.insert(student));
    }

    public void update(Student student) {
        executor.execute(() -> studentDao.update(student));
    }

    public void delete(Student student) {
        executor.execute(() -> studentDao.delete(student));
    }

    public LiveData<List<Student>> searchStudents(String query) {
        return studentDao.searchStudents(query);
    }
    public void deleteAll() {
        executor.execute(() -> studentDao.deleteAll());

    }
}