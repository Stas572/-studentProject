package com.example.students.repository;

import com.example.students.entity.Teacher;
import java.util.List;
import java.util.Map;

public interface TeacherRepository {
    Teacher create(Teacher teacher);
    List<Teacher> findAll();
    Teacher findById(int id);
    Teacher update(Teacher teacher);
    boolean delete(int id);
    List<Teacher> findByDepartment(String department);
    // запрос нагрузки преподавателей
    List<Map<String, Object>> getTeacherWorkload();
}