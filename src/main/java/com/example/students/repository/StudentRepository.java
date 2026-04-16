package com.example.students.repository;

import com.example.students.entity.Student;
import java.util.List;

public interface StudentRepository {
    Student create(Student student);
    List<Student> findAll();
    Student findById(int id);
    Student update(Student student);
    boolean delete(int id);
    List<Student> findByGroup(String groupName);   // поиск по группе
}