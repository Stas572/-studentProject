package com.example.students.repository;

import com.example.students.entity.Teacher;
import com.example.students.entity.Grade;
import com.example.students.entity.Student;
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
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@JdbcTest
@Import({JdbcTeacherRepository.class, JdbcGradeRepository.class, JdbcStudentRepository.class, JdbcDisciplineRepository.class})
@ActiveProfiles("test")
public class TeacherRepositoryTest {

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private GradeRepository gradeRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private DisciplineRepository disciplineRepository;

    @Autowired
    private DataSource dataSource;

    private int studentId, disciplineId;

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

        Student student = studentRepository.create(new Student(null, "Иванов Иван Иванович", "Б-123"));
        studentId = student.getId();
        Discipline discipline = disciplineRepository.create(new Discipline(null, "Математика", ""));
        disciplineId = discipline.getId();
    }

    @Test
    void testCreate() {
        Teacher teacher = new Teacher(null, "Сидорова Мария Павловна", "Физмат");
        Teacher created = teacherRepository.create(teacher);
        assertNotNull(created.getId());
        assertEquals("Сидорова Мария Павловна", created.getFio());
        assertEquals("Физмат", created.getDepartment());
    }

    @Test
    void testCreateWithEmptyFio() {
        Teacher teacher = new Teacher(null, "", "Физмат");
        assertThrows(IllegalArgumentException.class, () -> teacherRepository.create(teacher));
    }

    @Test
    void testFindAll() {
        teacherRepository.create(new Teacher(null, "Сидорова Мария Павловна", "Физмат"));
        teacherRepository.create(new Teacher(null, "Петров Петр Петрович", "ИВТ"));
        List<Teacher> list = teacherRepository.findAll();
        assertEquals(2, list.size());
    }

    @Test
    void testFindById() {
        Teacher teacher = new Teacher(null, "Сидорова Мария Павловна", "Физмат");
        Teacher created = teacherRepository.create(teacher);
        Teacher found = teacherRepository.findById(created.getId());
        assertNotNull(found);
        assertEquals(created.getId(), found.getId());
        assertEquals("Сидорова Мария Павловна", found.getFio());
    }

    @Test
    void testUpdate() {
        Teacher teacher = new Teacher(null, "Сидорова Мария Павловна", "Физмат");
        Teacher created = teacherRepository.create(teacher);
        created.setFio("Горбунок Мария Павловна");
        created.setDepartment("Прикладная математика");
        Teacher updated = teacherRepository.update(created);
        assertNotNull(updated);
        assertEquals("Горбунок Мария Павловна", updated.getFio());
        assertEquals("Прикладная математика", updated.getDepartment());

        Teacher found = teacherRepository.findById(created.getId());
        assertEquals("Горбунок Мария Павловна", found.getFio());
    }

    @Test
    void testDelete() {
        Teacher teacher = new Teacher(null, "Сидорова Мария Павловна", "Физмат");
        Teacher created = teacherRepository.create(teacher);
        boolean deleted = teacherRepository.delete(created.getId());
        assertTrue(deleted);
        assertNull(teacherRepository.findById(created.getId()));
    }

    @Test
    void testFindByDepartment() {
        teacherRepository.create(new Teacher(null, "Сидорова Мария Павловна", "Физмат"));
        teacherRepository.create(new Teacher(null, "Петров Петр Петрович", "ИВТ"));
        teacherRepository.create(new Teacher(null, "Горбунок Анна Михайловна", "ИВТ"));

        List<Teacher> ivt = teacherRepository.findByDepartment("ИВТ");
        assertEquals(2, ivt.size());
        assertTrue(ivt.stream().allMatch(t -> "ИВТ".equals(t.getDepartment())));

        List<Teacher> fizmat = teacherRepository.findByDepartment("Физмат");
        assertEquals(1, fizmat.size());
        assertEquals("Сидорова Мария Павловна", fizmat.getFirst().getFio());
    }

    @Test
    void testGetTeacherWorkload() {
        Teacher t1 = teacherRepository.create(new Teacher(null, "Сидорова Мария Павловна", "Физмат"));
        Teacher t2 = teacherRepository.create(new Teacher(null, "Петров Петр Петрович", "ИВТ"));

        // две оценки для t1 с разными датами (чтобы избежать уникальности)
        Grade grade1 = new Grade(null, studentId, disciplineId, t1.getId(), 4, LocalDate.now());
        Grade grade2 = new Grade(null, studentId, disciplineId, t1.getId(), 5, LocalDate.now().plusDays(1));
        gradeRepository.create(grade1);
        gradeRepository.create(grade2);

        List<Map<String, Object>> workload = teacherRepository.getTeacherWorkload();
        assertEquals(2, workload.size());

        Map<String, Object> w1 = workload.stream()
                .filter(m -> m.get("teacher_id").equals(t1.getId()))
                .findFirst().orElse(null);
        Map<String, Object> w2 = workload.stream()
                .filter(m -> m.get("teacher_id").equals(t2.getId()))
                .findFirst().orElse(null);

        assertNotNull(w1);
        assertNotNull(w2);

        assertEquals(2L, w1.get("discipline_count"));
        assertEquals(0L, w2.get("discipline_count"));
    }
}