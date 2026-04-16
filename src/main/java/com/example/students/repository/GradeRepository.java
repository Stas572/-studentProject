package com.example.students.repository;

import com.example.students.entity.Grade;
import java.util.List;
import java.util.Map;

public interface GradeRepository {
    Grade create(Grade grade);
    List<Grade> findAll();
    Grade findById(int id);
    Grade update(Grade grade);
    boolean delete(int id);
    List<Grade> findByStudentId(int studentId);
    List<Grade> findByDisciplineId(int disciplineId);
    // запрос должников
    List<Map<String, Object>> findFailingGradesWithDetails();
    // запрос среднего балла
    List<Map<String, Object>> findAverageGradesByDiscipline();
}