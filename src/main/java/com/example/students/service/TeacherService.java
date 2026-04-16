package com.example.students.service;

import com.example.students.entity.Teacher;
import com.example.students.repository.TeacherRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TeacherService {
    private final TeacherRepository repo;
    public TeacherService(TeacherRepository repo) { this.repo = repo; }
    public Teacher create(Teacher t) { return repo.create(t); }
    public List<Teacher> all() { return repo.findAll(); }
    public Teacher get(int id) { return repo.findById(id); }
    public Teacher update(Teacher t) { return repo.update(t); }
    public boolean delete(int id) { return repo.delete(id); }
    public List<Teacher> findByDepartment(String dept) { return repo.findByDepartment(dept); }
}