package com.example.students.service;

import com.example.students.entity.Student;
import com.example.students.repository.StudentRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class StudentService {
    private final StudentRepository repo;
    public StudentService(StudentRepository repo) { this.repo = repo; }
    public Student create(Student s) { return repo.create(s); }
    public List<Student> all() { return repo.findAll(); }
    public Student get(int id) { return repo.findById(id); }
    public Student update(Student s) { return repo.update(s); }
    public boolean delete(int id) { return repo.delete(id); }
    public List<Student> findByGroup(String group) { return repo.findByGroup(group); }
}