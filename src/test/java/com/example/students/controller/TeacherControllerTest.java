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

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestDatabaseInitializer.class)
@ActiveProfiles("test")
public class TeacherControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private DataSource dataSource;

    @BeforeEach
    void setup() throws Exception {
        try (Connection c = dataSource.getConnection(); Statement s = c.createStatement()) {
            s.execute("SET REFERENTIAL_INTEGRITY FALSE");
            s.execute("TRUNCATE TABLE grade");
            s.execute("TRUNCATE TABLE teacher");
            s.execute("TRUNCATE TABLE discipline");
            s.execute("TRUNCATE TABLE student");
            s.execute("ALTER TABLE teacher ALTER COLUMN id RESTART WITH 1");
            s.execute("ALTER TABLE student ALTER COLUMN id RESTART WITH 1");
            s.execute("ALTER TABLE discipline ALTER COLUMN id RESTART WITH 1");
            s.execute("ALTER TABLE grade ALTER COLUMN id RESTART WITH 1");
            s.execute("SET REFERENTIAL_INTEGRITY TRUE");
        }
    }

    @Test
    void testCreate() throws Exception {
        String json = "{\"fio\":\"Мария Иванова\",\"department\":\"Физмат\"}";
        mockMvc.perform(post("/api/teachers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.fio").value("Мария Иванова"))
                .andExpect(jsonPath("$.department").value("Физмат"));
    }

    @Test
    void testGetAll() throws Exception {
        mockMvc.perform(post("/api/teachers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fio\":\"Петр Сидоров\",\"department\":\"ИВТ\"}"));
        mockMvc.perform(get("/api/teachers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].fio").value("Петр Сидоров"));
    }

    @Test
    void testGetById() throws Exception {
        mockMvc.perform(post("/api/teachers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fio\":\"Анна Петрова\",\"department\":\"ИВТ\"}"));
        mockMvc.perform(get("/api/teachers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fio").value("Анна Петрова"));
    }

    @Test
    void testUpdate() throws Exception {
        mockMvc.perform(post("/api/teachers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fio\":\"Ольга Смирнова\",\"department\":\"ИВТ\"}"));
        String updateJson = "{\"fio\":\"Ольга Смирнова\",\"department\":\"Прикладная математика\"}";
        mockMvc.perform(put("/api/teachers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.department").value("Прикладная математика"));
    }

    @Test
    void testDelete() throws Exception {
        mockMvc.perform(post("/api/teachers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fio\":\"Игорь Васильев\",\"department\":\"ИВТ\"}"));
        mockMvc.perform(delete("/api/teachers/1"))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/teachers/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testSearchByDepartment() throws Exception {
        mockMvc.perform(post("/api/teachers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fio\":\"Иван Иванов\",\"department\":\"ИВТ\"}"));
        mockMvc.perform(post("/api/teachers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fio\":\"Петр Петров\",\"department\":\"ИВТ\"}"));
        mockMvc.perform(post("/api/teachers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fio\":\"Сергей Сергеев\",\"department\":\"Физмат\"}"));
        mockMvc.perform(get("/api/teachers/bydepartment?dept=ИВТ"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].fio").value("Иван Иванов"))
                .andExpect(jsonPath("$[1].fio").value("Петр Петров"));
    }

    @Test
    void testCreateWithEmptyFio() throws Exception {
        String json = "{\"fio\":\"\",\"department\":\"ИВТ\"}";
        mockMvc.perform(post("/api/teachers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }
}