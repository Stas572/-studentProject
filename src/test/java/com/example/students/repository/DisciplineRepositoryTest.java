package com.example.students.repository;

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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@JdbcTest
@Import(JdbcDisciplineRepository.class)
@ActiveProfiles("test")
public class DisciplineRepositoryTest {

    @Autowired
    private DisciplineRepository repository;

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    // метод выполняется перед каждым тестом, подготавливает базу данных
    void setup() throws Exception {
        try (Connection c = dataSource.getConnection(); Statement s = c.createStatement()) {
            // отключаем проверку внешних ключей, чтобы можно было удалять данные в любом порядке
            s.execute("SET REFERENTIAL_INTEGRITY FALSE");

            // очищаем все таблицы (TRUNCATE удаляет все строки и сбрасывает счётчики автоинкремента)
            s.execute("TRUNCATE TABLE grade");
            s.execute("TRUNCATE TABLE discipline");
            s.execute("TRUNCATE TABLE teacher");
            s.execute("TRUNCATE TABLE student");

            // сбрасываем автоинкремент для таблицы discipline (начинаем нумерацию с 1)
            s.execute("ALTER TABLE discipline ALTER COLUMN id RESTART WITH 1");

            // включаем обратно проверку внешних ключей
            s.execute("SET REFERENTIAL_INTEGRITY TRUE");
        }
        // После этой процедуры каждая таблица пуста, а id дисциплин будут начинаться с 1.
        // Это гарантирует, что тесты не зависят друг от друга и можно точно проверять id.
    }

    @Test
    void testCreate() {
        Discipline discipline = new Discipline(null, "Математика", "Высшая математика");
        Discipline created = repository.create(discipline);
        assertNotNull(created.getId());
        assertEquals("Математика", created.getName());
        assertEquals("Высшая математика", created.getDescription());
    }

    @Test
    void testCreateWithEmptyName() {
        Discipline discipline = new Discipline(null, "", "Описание");
        assertThrows(IllegalArgumentException.class, () -> repository.create(discipline));
    }

    @Test
    void testFindAll() {
        repository.create(new Discipline(null, "Математика", ""));
        repository.create(new Discipline(null, "Физика", ""));
        List<Discipline> list = repository.findAll();
        assertEquals(2, list.size());
    }

    @Test
    void testFindById() {
        Discipline discipline = new Discipline(null, "Математика", "");
        Discipline created = repository.create(discipline);
        Discipline found = repository.findById(created.getId());
        assertNotNull(found);
        assertEquals(created.getId(), found.getId());
        assertEquals("Математика", found.getName());
    }

    @Test
    void testUpdate() {
        Discipline discipline = new Discipline(null, "Математика", "");
        Discipline created = repository.create(discipline);
        created.setName("Физика");
        created.setDescription("Общая физика");
        Discipline updated = repository.update(created);
        assertNotNull(updated);
        assertEquals("Физика", updated.getName());
        assertEquals("Общая физика", updated.getDescription());

        Discipline found = repository.findById(created.getId());
        assertEquals("Физика", found.getName());
    }

    @Test
    void testDelete() {
        Discipline discipline = new Discipline(null, "Математика", "");
        Discipline created = repository.create(discipline);
        boolean deleted = repository.delete(created.getId());
        assertTrue(deleted);
        assertNull(repository.findById(created.getId()));
    }

    @Test
    void testFindByName() {
        repository.create(new Discipline(null, "Математика", ""));
        repository.create(new Discipline(null, "Высшая математика", ""));
        repository.create(new Discipline(null, "Физика", ""));

        List<Discipline> found = repository.findByName("матем");
        assertEquals(2, found.size());
        assertTrue(found.stream().allMatch(d -> d.getName().toLowerCase().contains("матем")));
    }
}