package com.example.students.entity;

// сущность студент
public class Student {
    private Integer id;
    private String fio;
    private String groupName;

    public Student() {}

    public Student(Integer id, String fio, String groupName) {
        this.id = id;
        this.fio = fio;
        this.groupName = groupName;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getFio() { return fio; }
    public void setFio(String fio) { this.fio = fio; }

    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }
}