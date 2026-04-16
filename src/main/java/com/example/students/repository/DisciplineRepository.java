package com.example.students.repository;

import com.example.students.entity.Discipline;
import java.util.List;

public interface DisciplineRepository {
    Discipline create(Discipline discipline);
    List<Discipline> findAll();
    Discipline findById(int id);
    Discipline update(Discipline discipline);
    boolean delete(int id);
    List<Discipline> findByName(String name);
}