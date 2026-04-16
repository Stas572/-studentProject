package com.example.students.service;

import com.example.students.entity.Discipline;
import com.example.students.repository.DisciplineRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DisciplineService {
    private final DisciplineRepository repo;
    public DisciplineService(DisciplineRepository repo) { this.repo = repo; }
    public Discipline create(Discipline d) { return repo.create(d); }
    public List<Discipline> all() { return repo.findAll(); }
    public Discipline get(int id) { return repo.findById(id); }
    public Discipline update(Discipline d) { return repo.update(d); }
    public boolean delete(int id) { return repo.delete(id); }
    public List<Discipline> findByName(String name) { return repo.findByName(name); }
}