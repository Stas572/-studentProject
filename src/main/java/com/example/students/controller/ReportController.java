package com.example.students.controller;

import com.example.students.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

// запросики
@RestController
@RequestMapping("/api/reports")
public class ReportController {

	private final ReportService reportService;

	public ReportController(ReportService reportService) {
		this.reportService = reportService;
	}

	// 1. есть хоть одна двойка (должники)
	@GetMapping("/failing-grades")
	public ResponseEntity<List<Map<String, Object>>> failingGrades() {
		return ResponseEntity.ok(reportService.getFailingGradesWithDetails());
	}

	// 2. нагрузка преподавателей (количество дисциплин)
	@GetMapping("/teacher-workload")
	public ResponseEntity<List<Map<String, Object>>> teacherWorkload() {
		return ResponseEntity.ok(reportService.getTeacherWorkload());
	}

	// 3. средний балл по дисциплинам
	@GetMapping("/discipline-averages")
	public ResponseEntity<List<Map<String, Object>>> disciplineAverages() {
		return ResponseEntity.ok(reportService.getDisciplineAverages());
	}
}