package com.example.students.controller;

import com.example.students.entity.Grade;
import com.example.students.service.GradeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// rest контроллер для оценки
@RestController
@RequestMapping("/api/grades")
public class GradeController {

    private final GradeService service;
    public GradeController(GradeService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<Grade> create(@RequestBody Grade g) {
        return ResponseEntity.status(201).body(service.create(g));
    }

    @GetMapping
    public ResponseEntity<List<Grade>> all() {
        return ResponseEntity.ok(service.all());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Grade> get(@PathVariable int id) {
        Grade g = service.get(id);
        if (g == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(g);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Grade> update(@PathVariable int id, @RequestBody Grade g) {
        g.setId(id);
        Grade updated = service.update(g);
        if (updated == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        boolean deleted = service.delete(id);
        if (!deleted) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }

    // оценки по студенту
    @GetMapping("/bystudent/{studentId}")
    public ResponseEntity<List<Grade>> byStudent(@PathVariable int studentId) {
        return ResponseEntity.ok(service.findByStudent(studentId));
    }

    // оценки по дисциплине
    @GetMapping("/bydiscipline/{disciplineId}")
    public ResponseEntity<List<Grade>> byDiscipline(@PathVariable int disciplineId) {
        return ResponseEntity.ok(service.findByDiscipline(disciplineId));
    }
}