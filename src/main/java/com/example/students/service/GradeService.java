package com.example.students.service;

import com.example.students.entity.Grade;
import com.example.students.repository.GradeRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class GradeService {
    private final GradeRepository repo;
    public GradeService(GradeRepository repo) { this.repo = repo; }
    public Grade create(Grade g) { return repo.create(g); }
    public List<Grade> all() { return repo.findAll(); }
    public Grade get(int id) { return repo.findById(id); }
    public Grade update(Grade g) { return repo.update(g); }
    public boolean delete(int id) { return repo.delete(id); }
    public List<Grade> findByStudent(int studentId) { return repo.findByStudentId(studentId); }
    public List<Grade> findByDiscipline(int disciplineId) { return repo.findByDisciplineId(disciplineId); }
}