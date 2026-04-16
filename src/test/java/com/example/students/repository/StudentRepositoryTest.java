package com.example.students.repository;

import com.example.students.entity.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@JdbcTest
@Import(JdbcStudentRepository.class)
@ActiveProfiles("test")
public class StudentRepositoryTest {

    @Autowired
    private StudentRepository repository;

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    void setup() throws Exception {
        try (Connection c = dataSource.getConnection(); Statement s = c.createStatement()) {
            s.execute("SET REFERENTIAL_INTEGRITY FALSE");
            s.execute("TRUNCATE TABLE grade");
            s.execute("TRUNCATE TABLE student");
            s.execute("TRUNCATE TABLE discipline");
            s.execute("TRUNCATE TABLE teacher");
            s.execute("ALTER TABLE student ALTER COLUMN id RESTART WITH 1");
            s.execute("SET REFERENTIAL_INTEGRITY TRUE");
        }
    }

    @Test
    void testCreate() {
        Student student = new Student(null, "Иванов Иван Иванович", "Б-123");
        Student created = repository.create(student);
        assertNotNull(created.getId());
        assertEquals("Иванов Иван Иванович", created.getFio());
        assertEquals("Б-123", created.getGroupName());
    }

    @Test
    void testCreateWithEmptyFio() {
        Student student = new Student(null, "", "Б-123");
        assertThrows(IllegalArgumentException.class, () -> repository.create(student));
    }

    @Test
    void testFindAll() {
        repository.create(new Student(null, "Иванов Иван Иванович", "Б-123"));
        repository.create(new Student(null, "Петров Петр Петрович", "Б-124"));
        List<Student> list = repository.findAll();
        assertEquals(2, list.size());
    }

    @Test
    void testFindById() {
        Student student = new Student(null, "Иванов Иван Иванович", "Б-123");
        Student created = repository.create(student);
        Student found = repository.findById(created.getId());
        assertNotNull(found);
        assertEquals(created.getId(), found.getId());
        assertEquals("Иванов Иван Иванович", found.getFio());
    }

    @Test
    void testUpdate() {
        Student student = new Student(null, "Иванов Иван Иванович", "Б-123");
        Student created = repository.create(student);
        created.setFio("Петров Пётр Петрович");
        created.setGroupName("Б-124");
        Student updated = repository.update(created);
        assertNotNull(updated);
        assertEquals("Петров Пётр Петрович", updated.getFio());
        assertEquals("Б-124", updated.getGroupName());

        Student found = repository.findById(created.getId());
        assertEquals("Петров Пётр Петрович", found.getFio());
    }

    @Test
    void testDelete() {
        Student student = new Student(null, "Иванов Иван Иванович", "Б-123");
        Student created = repository.create(student);
        boolean deleted = repository.delete(created.getId());
        assertTrue(deleted);
        assertNull(repository.findById(created.getId()));
    }

    @Test
    void testFindByGroup() {
        repository.create(new Student(null, "Иванов Иван Иванович", "Б-123"));
        repository.create(new Student(null, "Сидорова Мария Павловна", "Б-123"));
        repository.create(new Student(null, "Петров Пётр Петрович", "А-456"));

        List<Student> groupB123 = repository.findByGroup("Б-123");
        assertEquals(2, groupB123.size());
        assertTrue(groupB123.stream().allMatch(s -> "Б-123".equals(s.getGroupName())));

        List<Student> groupA456 = repository.findByGroup("А-456");
        assertEquals(1, groupA456.size());
        assertEquals("Петров Пётр Петрович", groupA456.getFirst().getFio());
    }
}