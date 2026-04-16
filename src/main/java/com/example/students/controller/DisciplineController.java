package com.example.students.controller;

import com.example.students.entity.Discipline;
import com.example.students.service.DisciplineService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// rest контроллер для дисциплины
@RestController
@RequestMapping("/api/disciplines")
public class DisciplineController {

    private final DisciplineService service;
    public DisciplineController(DisciplineService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<Discipline> create(@RequestBody Discipline d) {
        return ResponseEntity.status(201).body(service.create(d));
    }

    @GetMapping
    public ResponseEntity<List<Discipline>> all() {
        return ResponseEntity.ok(service.all());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Discipline> get(@PathVariable int id) {
        Discipline d = service.get(id);
        if (d == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(d);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Discipline> update(@PathVariable int id, @RequestBody Discipline d) {
        d.setId(id);
        Discipline updated = service.update(d);
        if (updated == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        boolean deleted = service.delete(id);
        if (!deleted) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }

    // поиск по названию (частичное)
    @GetMapping("/byname")
    public ResponseEntity<List<Discipline>> byName(@RequestParam String name) {
        return ResponseEntity.ok(service.findByName(name));
    }
}