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
public class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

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
            s.execute("ALTER TABLE teacher ALTER COLUMN id RESTART WITH 1");
            s.execute("ALTER TABLE discipline ALTER COLUMN id RESTART WITH 1");
            s.execute("ALTER TABLE grade ALTER COLUMN id RESTART WITH 1");
            s.execute("SET REFERENTIAL_INTEGRITY TRUE");
        }
    }

    @Test
    void testCreateAndGet() throws Exception {
        String json = "{\"fio\":\"Иван Петров\",\"groupName\":\"Б-123\"}";

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.fio").value("Иван Петров"))
                .andExpect(jsonPath("$.groupName").value("Б-123"));

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fio").value("Иван Петров"));

        mockMvc.perform(get("/api/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fio").value("Иван Петров"));
    }

    @Test
    void testUpdate() throws Exception {
        String createJson = "{\"fio\":\"Иван Петров\",\"groupName\":\"Б-123\"}";
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated());

        String updateJson = "{\"fio\":\"Пётр Иванов\",\"groupName\":\"Б-124\"}";
        mockMvc.perform(put("/api/students/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fio").value("Пётр Иванов"))
                .andExpect(jsonPath("$.groupName").value("Б-124"));
    }

    @Test
    void testDelete() throws Exception {
        String createJson = "{\"fio\":\"Иван Петров\",\"groupName\":\"Б-123\"}";
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/students/1"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/students/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testSearchByGroup() throws Exception {
        String s1 = "{\"fio\":\"Иван Петров\",\"groupName\":\"Б-123\"}";
        String s2 = "{\"fio\":\"Мария Иванова\",\"groupName\":\"Б-123\"}";
        String s3 = "{\"fio\":\"Петр Сидоров\",\"groupName\":\"А-456\"}";
        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(s1));
        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(s2));
        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(s3));

        mockMvc.perform(get("/api/students/bygroup?group=Б-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].fio").value("Иван Петров"))
                .andExpect(jsonPath("$[1].fio").value("Мария Иванова"));
    }

    @Test
    void testCreateWithEmptyFio() throws Exception {
        String json = "{\"fio\":\"\",\"groupName\":\"Б-123\"}";
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }
}