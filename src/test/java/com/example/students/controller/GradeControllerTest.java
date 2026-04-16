package com.example.students.controller;

import com.example.students.TestDatabaseInitializer;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestDatabaseInitializer.class)
@ActiveProfiles("test")
public class GradeControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private DataSource dataSource;
    private ObjectMapper mapper = new ObjectMapper();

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

        // вставляем тестовые данные для внешних ключей
        try (Connection c = dataSource.getConnection()) {
            PreparedStatement ps = c.prepareStatement("INSERT INTO student(fio, group_name) VALUES (?,?)", Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, "Иван Петров");
            ps.setString(2, "Б-123");
            ps.executeUpdate();
            var rs = ps.getGeneratedKeys();
            rs.next();
            studentId = rs.getInt(1);

            ps = c.prepareStatement("INSERT INTO discipline(name, description) VALUES (?,?)", Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, "Математика");
            ps.setString(2, "");
            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            rs.next();
            disciplineId = rs.getInt(1);

            ps = c.prepareStatement("INSERT INTO teacher(fio, department) VALUES (?,?)", Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, "Мария Иванова");
            ps.setString(2, "Физмат");
            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            rs.next();
            teacherId = rs.getInt(1);
        }
    }

    @Test
    void testCreateValidGrade() throws Exception {
        Map<String, Object> gradeMap = new HashMap<>();
        gradeMap.put("studentId", studentId);
        gradeMap.put("disciplineId", disciplineId);
        gradeMap.put("teacherId", teacherId);
        gradeMap.put("grade", 4);
        gradeMap.put("date", LocalDate.now().toString());

        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(gradeMap)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.grade").value(4));
    }

    @Test
    void testCreateInvalidGradeOutOfRange() throws Exception {
        Map<String, Object> gradeMap = new HashMap<>();
        gradeMap.put("studentId", studentId);
        gradeMap.put("disciplineId", disciplineId);
        gradeMap.put("teacherId", teacherId);
        gradeMap.put("grade", 6);
        gradeMap.put("date", LocalDate.now().toString());

        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(gradeMap)))
                .andExpect(status().isBadRequest()); // теперь ожидаем 400
    }

    @Test
    void testCreateDuplicateGrade() throws Exception {
        Map<String, Object> gradeMap = new HashMap<>();
        gradeMap.put("studentId", studentId);
        gradeMap.put("disciplineId", disciplineId);
        gradeMap.put("teacherId", teacherId);
        gradeMap.put("grade", 4);
        gradeMap.put("date", LocalDate.now().toString());

        // первая успешная
        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(gradeMap)))
                .andExpect(status().isCreated());

        // дубликат
        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(gradeMap)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetAll() throws Exception {
        Map<String, Object> gradeMap = new HashMap<>();
        gradeMap.put("studentId", studentId);
        gradeMap.put("disciplineId", disciplineId);
        gradeMap.put("teacherId", teacherId);
        gradeMap.put("grade", 5);
        gradeMap.put("date", LocalDate.now().toString());
        mockMvc.perform(post("/api/grades")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(gradeMap)));

        mockMvc.perform(get("/api/grades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].grade").value(5));
    }

    @Test
    void testGetById() throws Exception {
        Map<String, Object> gradeMap = new HashMap<>();
        gradeMap.put("studentId", studentId);
        gradeMap.put("disciplineId", disciplineId);
        gradeMap.put("teacherId", teacherId);
        gradeMap.put("grade", 3);
        gradeMap.put("date", LocalDate.now().toString());
        String response = mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(gradeMap)))
                .andReturn().getResponse().getContentAsString();

        mockMvc.perform(get("/api/grades/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grade").value(3));
    }

    @Test
    void testUpdate() throws Exception {
        Map<String, Object> gradeMap = new HashMap<>();
        gradeMap.put("studentId", studentId);
        gradeMap.put("disciplineId", disciplineId);
        gradeMap.put("teacherId", teacherId);
        gradeMap.put("grade", 2);
        gradeMap.put("date", LocalDate.now().toString());
        mockMvc.perform(post("/api/grades")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(gradeMap)));

        Map<String, Object> updateMap = new HashMap<>();
        updateMap.put("studentId", studentId);
        updateMap.put("disciplineId", disciplineId);
        updateMap.put("teacherId", teacherId);
        updateMap.put("grade", 4);
        updateMap.put("date", LocalDate.now().toString());

        mockMvc.perform(put("/api/grades/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(updateMap)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grade").value(4));
    }

    @Test
    void testDelete() throws Exception {
        Map<String, Object> gradeMap = new HashMap<>();
        gradeMap.put("studentId", studentId);
        gradeMap.put("disciplineId", disciplineId);
        gradeMap.put("teacherId", teacherId);
        gradeMap.put("grade", 4);
        gradeMap.put("date", LocalDate.now().toString());
        mockMvc.perform(post("/api/grades")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(gradeMap)));

        mockMvc.perform(delete("/api/grades/1"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/grades/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testFindByStudent() throws Exception {
        Map<String, Object> g1 = new HashMap<>();
        g1.put("studentId", studentId);
        g1.put("disciplineId", disciplineId);
        g1.put("teacherId", teacherId);
        g1.put("grade", 5);
        g1.put("date", LocalDate.now().toString());
        mockMvc.perform(post("/api/grades")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(g1)));

        Map<String, Object> g2 = new HashMap<>();
        g2.put("studentId", studentId);
        g2.put("disciplineId", disciplineId);
        g2.put("teacherId", teacherId);
        g2.put("grade", 4);
        g2.put("date", LocalDate.now().plusDays(1).toString()); // другая дата, чтобы не дубликат
        mockMvc.perform(post("/api/grades")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(g2)));

        mockMvc.perform(get("/api/grades/bystudent/" + studentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void testFindByDiscipline() throws Exception {
        Map<String, Object> g = new HashMap<>();
        g.put("studentId", studentId);
        g.put("disciplineId", disciplineId);
        g.put("teacherId", teacherId);
        g.put("grade", 5);
        g.put("date", LocalDate.now().toString());
        mockMvc.perform(post("/api/grades")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(g)));

        mockMvc.perform(get("/api/grades/bydiscipline/" + disciplineId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}