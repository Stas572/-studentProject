package com.example.students.service;

import com.example.students.repository.GradeRepository;
import com.example.students.repository.TeacherRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {
	private final GradeRepository gradeRepo;
	private final TeacherRepository teacherRepo;

	public ReportService(GradeRepository gradeRepo, TeacherRepository teacherRepo) {
		this.gradeRepo = gradeRepo;
		this.teacherRepo = teacherRepo;
	}

	public List<Map<String, Object>> getFailingGradesWithDetails() {
		return gradeRepo.findFailingGradesWithDetails();
	}

	public List<Map<String, Object>> getTeacherWorkload() {
		return teacherRepo.getTeacherWorkload();
	}

	public List<Map<String, Object>> getDisciplineAverages() {
		return gradeRepo.findAverageGradesByDiscipline();
	}
}