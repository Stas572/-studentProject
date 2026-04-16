package com.example.students.controller;

import com.example.students.TestDatabaseInitializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest                 // запускаем контекст Spring для интеграционных тестов
@AutoConfigureMockMvc           // настраиваем MockMvc для имитации HTTP-запросов
@Import(TestDatabaseInitializer.class)  // подключаем инициализатор тестовой БД
@ActiveProfiles("test")         // активируем профиль "test" (используется application-test.properties)
public class DisciplineControllerTest {

    @Autowired private MockMvc mockMvc;        // инструмент для тестирования контроллеров
    @Autowired private DataSource dataSource;  // источник данных для прямого доступа к БД

    @BeforeEach
    // очищаем все таблицы и сбрасываем автоинкремент перед каждым тестом
    void setup() throws Exception {
        try (Connection c = dataSource.getConnection(); Statement s = c.createStatement()) {
            // отключаем проверку внешних ключей, чтобы можно было очистить таблицы в любом порядке
            s.execute("SET REFERENTIAL_INTEGRITY FALSE");
            // удаляем все данные из таблиц
            s.execute("TRUNCATE TABLE grade");
            s.execute("TRUNCATE TABLE discipline");
            s.execute("TRUNCATE TABLE teacher");
            s.execute("TRUNCATE TABLE student");
            // сбрасываем счётчики автоинкремента на 1
            s.execute("ALTER TABLE discipline ALTER COLUMN id RESTART WITH 1");
            s.execute("ALTER TABLE student ALTER COLUMN id RESTART WITH 1");
            s.execute("ALTER TABLE teacher ALTER COLUMN id RESTART WITH 1");
            s.execute("ALTER TABLE grade ALTER COLUMN id RESTART WITH 1");
            // включаем обратно проверку внешних ключей
            s.execute("SET REFERENTIAL_INTEGRITY TRUE");
        }
    }

    @Test
        // тест успешного создания дисциплины
    void testCreate() throws Exception {
        String json = "{\"name\":\"Математика\",\"description\":\"Высшая математика\"}";
        mockMvc.perform(post("/api/disciplines")          // отправляем POST-запрос
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())          // ожидаем статус 201
                .andExpect(jsonPath("$.id").isNumber())   // проверяем, что id вернулся числом
                .andExpect(jsonPath("$.name").value("Математика"));
    }

    @Test
        // тест получения списка всех дисциплин
    void testGetAll() throws Exception {
        // сначала создаём одну дисциплину
        mockMvc.perform(post("/api/disciplines")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Физика\",\"description\":\"\"}"));

        mockMvc.perform(get("/api/disciplines"))          // отправляем GET-запрос
                .andExpect(status().isOk())               // ожидаем 200 OK
                .andExpect(jsonPath("$.length()").value(1))  // проверяем, что в ответе один элемент
                .andExpect(jsonPath("$[0].name").value("Физика"));
    }

    @Test
        // тест получения дисциплины по id
    void testGetById() throws Exception {
        // создаём дисциплину
        mockMvc.perform(post("/api/disciplines")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Химия\",\"description\":\"\"}"));

        mockMvc.perform(get("/api/disciplines/1"))        // запрашиваем по id = 1
                .andExpect(status().isOk())               // ожидаем 200
                .andExpect(jsonPath("$.name").value("Химия"));
    }

    @Test
        // тест обновления дисциплины
    void testUpdate() throws Exception {
        // создаём дисциплину
        mockMvc.perform(post("/api/disciplines")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Биология\",\"description\":\"\"}"));

        String updateJson = "{\"name\":\"Биология (углублённая)\",\"description\":\"\"}";
        mockMvc.perform(put("/api/disciplines/1")         // отправляем PUT-запрос на обновление
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())                // ожидаем 200
                .andExpect(jsonPath("$.name").value("Биология (углублённая)"));
    }

    @Test
        // тест удаления дисциплины
    void testDelete() throws Exception {
        // создаём дисциплину
        mockMvc.perform(post("/api/disciplines")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Информатика\",\"description\":\"\"}"));

        mockMvc.perform(delete("/api/disciplines/1"))     // отправляем DELETE-запрос
                .andExpect(status().isNoContent());       // ожидаем 204 No Content

        mockMvc.perform(get("/api/disciplines/1"))        // проверяем, что дисциплина больше не существует
                .andExpect(status().isNotFound());        // ожидаем 404
    }

    @Test
        // тест поиска дисциплины по части названия (регистронезависимо)
    void testSearchByName() throws Exception {
        // создаём две дисциплины
        mockMvc.perform(post("/api/disciplines")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Алгебра\",\"description\":\"\"}"));
        mockMvc.perform(post("/api/disciplines")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Геометрия\",\"description\":\"\"}"));

        // ищем по подстроке "геом"
        mockMvc.perform(get("/api/disciplines/byname?name=геом"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))   // должна найтись только "Геометрия"
                .andExpect(jsonPath("$[0].name").value("Геометрия"));
    }

    @Test
        // тест создания дисциплины с пустым названием (ожидаем ошибку валидации)
    void testCreateWithEmptyName() throws Exception {
        String json = "{\"name\":\"\",\"description\":\"\"}";
        mockMvc.perform(post("/api/disciplines")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());       // ожидаем 400 Bad Request
    }
}