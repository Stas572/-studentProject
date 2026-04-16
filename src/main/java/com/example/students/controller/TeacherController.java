package com.example.students.controller;

import com.example.students.entity.Teacher;
import com.example.students.service.TeacherService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// rest контроллер для преподавателя
@RestController
@RequestMapping("/api/teachers")
public class TeacherController {

    private final TeacherService service;
    public TeacherController(TeacherService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<Teacher> create(@RequestBody Teacher t) {
        return ResponseEntity.status(201).body(service.create(t));
    }

    @GetMapping
    public ResponseEntity<List<Teacher>> all() {
        return ResponseEntity.ok(service.all());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Teacher> get(@PathVariable int id) {
        Teacher t = service.get(id);
        if (t == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(t);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Teacher> update(@PathVariable int id, @RequestBody Teacher t) {
        t.setId(id);
        Teacher updated = service.update(t);
        if (updated == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        boolean deleted = service.delete(id);
        if (!deleted) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }

    // поиск по кафедре
    @GetMapping("/bydepartment")
    public ResponseEntity<List<Teacher>> byDepartment(@RequestParam String dept) {
        return ResponseEntity.ok(service.findByDepartment(dept));
    }
}