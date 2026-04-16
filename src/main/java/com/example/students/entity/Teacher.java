package com.example.students.entity;

// сущность преподаватель
public class Teacher {
    private Integer id;
    private String fio;
    private String department;

    public Teacher() {}

    public Teacher(Integer id, String fio, String department) {
        this.id = id;
        this.fio = fio;
        this.department = department;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getFio() { return fio; }
    public void setFio(String fio) { this.fio = fio; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
}