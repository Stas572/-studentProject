package com.example.students.entity;

import java.time.LocalDate;

// сущность оценка
public class Grade {
    private Integer id;
    private Integer studentId;
    private Integer disciplineId;
    private Integer teacherId;
    private Integer grade;
    private LocalDate date;

    public Grade() {}

    public Grade(Integer id, Integer studentId, Integer disciplineId, Integer teacherId,
                 Integer grade, LocalDate date) {
        this.id = id;
        this.studentId = studentId;
        this.disciplineId = disciplineId;
        this.teacherId = teacherId;
        setGrade(grade);
        this.date = date;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getStudentId() { return studentId; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }

    public Integer getDisciplineId() { return disciplineId; }
    public void setDisciplineId(Integer disciplineId) { this.disciplineId = disciplineId; }

    public Integer getTeacherId() { return teacherId; }
    public void setTeacherId(Integer teacherId) { this.teacherId = teacherId; }

    public Integer getGrade() { return grade; }
    public void setGrade(Integer grade) {
        if (grade != null && (grade < 2 || grade > 5)) {
            throw new IllegalArgumentException("Оценка должна быть от 2 до 5");
        }
        this.grade = grade;
    }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
}