package com.example.students.repository;

import com.example.students.entity.Grade;
import com.example.students.entity.Student;
import com.example.students.entity.Teacher;
import com.example.students.entity.Discipline;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@JdbcTest
@Import({JdbcGradeRepository.class, JdbcStudentRepository.class, JdbcTeacherRepository.class, JdbcDisciplineRepository.class})
@ActiveProfiles("test")
public class GradeRepositoryTest {

    @Autowired private GradeRepository gradeRepo;
    @Autowired private StudentRepository studentRepo;
    @Autowired private TeacherRepository teacherRepo;
    @Autowired private DisciplineRepository disciplineRepo;
    @Autowired private DataSource dataSource;

    private int studentId, disciplineId, teacherId;

    @BeforeEach
    void setup() throws Exception {
        try (Connection c = dataSource.getConnection(); Statement s = c.createStatement()) {
            s.execute("SET REFERENTIAL_INTEGRITY FALSE");
            s.execute("TRUNCATE TABLE grade");
            s.execute("TRUNCATE TABLE student");
            s.execute("TRUNCATE TABLE discipline");
            s.execute("TRUNCATE TABLE teacher");
            s.execute("ALTER TABLE student ALTER COLUMN id RESTART WITH 1");
            s.execute("ALTER TABLE teacher ALTER COLUMN id RESTART WITH 1");
            s.execute("ALTER TABLE discipline ALTER COLUMN id RESTART WITH 1");
            s.execute("ALTER TABLE grade ALTER COLUMN id RESTART WITH 1");
            s.execute("SET REFERENTIAL_INTEGRITY TRUE");
        }

        Student student = studentRepo.create(new Student(null, "Иван Петров", "Б-123"));
        studentId = student.getId();
        Teacher teacher = teacherRepo.create(new Teacher(null, "Мария Иванова", "Физмат"));
        teacherId = teacher.getId();
        Discipline discipline = disciplineRepo.create(new Discipline(null, "Математика", ""));
        disciplineId = discipline.getId();
    }

    @Test
    void testCreateValidGrade() {
        Grade g = new Grade(null, studentId, disciplineId, teacherId, 4, LocalDate.now());
        Grade created = gradeRepo.create(g);
        assertNotNull(created.getId());
        assertEquals(4, created.getGrade());
    }

    @Test
    void testCreateInvalidGradeOutOfRange() {
        assertThrows(IllegalArgumentException.class, () -> new Grade(null, studentId, disciplineId, teacherId, 6, LocalDate.now()));
    }

    @Test
    void testCreateDuplicateGrade() {
        Grade g1 = new Grade(null, studentId, disciplineId, teacherId, 4, LocalDate.now());
        gradeRepo.create(g1);
        Grade g2 = new Grade(null, studentId, disciplineId, teacherId, 5, LocalDate.now());
        assertThrows(IllegalArgumentException.class, () -> gradeRepo.create(g2));
    }

    @Test
    void testFindById() {
        Grade g = new Grade(null, studentId, disciplineId, teacherId, 3, LocalDate.now());
        Grade created = gradeRepo.create(g);
        Grade found = gradeRepo.findById(created.getId());
        assertNotNull(found);
        assertEquals(3, found.getGrade());
    }

    @Test
    void testUpdate() {
        Grade g = new Grade(null, studentId, disciplineId, teacherId, 2, LocalDate.now());
        Grade created = gradeRepo.create(g);
        created.setGrade(5);
        Grade updated = gradeRepo.update(created);
        assertNotNull(updated);
        assertEquals(5, updated.getGrade());
    }

    @Test
    void testDelete() {
        Grade g = new Grade(null, studentId, disciplineId, teacherId, 4, LocalDate.now());
        Grade created = gradeRepo.create(g);
        boolean deleted = gradeRepo.delete(created.getId());
        assertTrue(deleted);
        assertNull(gradeRepo.findById(created.getId()));
    }

    @Test
    void testFindByStudentId() {
        Grade g1 = new Grade(null, studentId, disciplineId, teacherId, 4, LocalDate.now());
        Grade g2 = new Grade(null, studentId, disciplineId, teacherId, 5, LocalDate.now().plusDays(1));
        gradeRepo.create(g1);
        gradeRepo.create(g2);
        List<Grade> grades = gradeRepo.findByStudentId(studentId);
        assertEquals(2, grades.size());
    }

    @Test
    void testFindByDisciplineId() {
        Grade g = new Grade(null, studentId, disciplineId, teacherId, 4, LocalDate.now());
        gradeRepo.create(g);
        List<Grade> grades = gradeRepo.findByDisciplineId(disciplineId);
        assertEquals(1, grades.size());
    }

    @Test
    void testFailingGrades() {
        Grade good = new Grade(null, studentId, disciplineId, teacherId, 4, LocalDate.now());
        Grade bad = new Grade(null, studentId, disciplineId, teacherId, 2, LocalDate.now().plusDays(1)); // другая дата
        gradeRepo.create(good);
        gradeRepo.create(bad);
        var failing = gradeRepo.findFailingGradesWithDetails();
        assertEquals(1, failing.size());
        assertEquals(2, failing.getFirst().get("grade"));
    }

    @Test
    void testAverageGradesByDiscipline() {
        Grade g1 = new Grade(null, studentId, disciplineId, teacherId, 4, LocalDate.now());
        Grade g2 = new Grade(null, studentId, disciplineId, teacherId, 5, LocalDate.now().plusDays(1));
        gradeRepo.create(g1);
        gradeRepo.create(g2);
        var averages = gradeRepo.findAverageGradesByDiscipline();
        assertEquals(1, averages.size());
        assertEquals(4.5, (double) averages.getFirst().get("avg_grade"), 0.001);
    }
}