package com.example.students.repository;

import com.example.students.entity.Grade;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
// jdbc реализация репозитория для оценок
public class JdbcGradeRepository implements GradeRepository {

    private final DataSource dataSource;

    public JdbcGradeRepository(DataSource dataSource) {
        this.dataSource = dataSource; // получаем источник соединений с базой
    }

    // преобразует текущую строку ResultSet в объект Grade
    private Grade rowToGrade(ResultSet rs) throws SQLException {
        return new Grade(
                rs.getInt("id"),
                (Integer) rs.getObject("student_id"),   // допускаем null
                (Integer) rs.getObject("discipline_id"),
                (Integer) rs.getObject("teacher_id"),
                (Integer) rs.getObject("grade"),
                rs.getDate("date") == null ? null : rs.getDate("date").toLocalDate()
        );
    }

    @Override
    public Grade create(Grade grade) {
        // базовая валидация
        if (grade.getStudentId() == null) throw new IllegalArgumentException("ID студента обязателен");
        if (grade.getDisciplineId() == null) throw new IllegalArgumentException("ID дисциплины обязателен");
        if (grade.getTeacherId() == null) throw new IllegalArgumentException("ID преподавателя обязателен");
        if (grade.getGrade() == null) throw new IllegalArgumentException("Оценка обязательна");
        if (grade.getGrade() < 2 || grade.getGrade() > 5) throw new IllegalArgumentException("Оценка должна быть от 2 до 5");
        if (grade.getDate() == null) throw new IllegalArgumentException("Дата обязательна");

        var sql = "insert into grade(student_id, discipline_id, teacher_id, grade, date) values(?,?,?,?,?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setGradeParams(ps, grade);   // заполняем параметры запроса
            ps.executeUpdate();           // выполняем вставку
            // получаем сгенерированный базой id
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) grade.setId(rs.getInt(1));
            }
            return grade;
        } catch (SQLException e) {
            // проверяем, не нарушено ли уникальное ограничение (код 23505 в H2)
            if (e.getErrorCode() == 23505 || e.getMessage().contains("unique_student_discipline_date")) {
                throw new IllegalArgumentException("Оценка для этого студента по данной дисциплине за эту дату уже существует");
            }
            throw new RuntimeException(e); // остальные SQL ошибки пробрасываем как runtime
        }
    }

    // заполняет параметры PreparedStatement для оценки
    private void setGradeParams(PreparedStatement ps, Grade g) throws SQLException {
        ps.setInt(1, g.getStudentId());
        ps.setInt(2, g.getDisciplineId());
        ps.setInt(3, g.getTeacherId());
        ps.setInt(4, g.getGrade());
        ps.setDate(5, Date.valueOf(g.getDate())); // преобразуем LocalDate в java.sql.Date
    }

    @Override
    public List<Grade> findAll() {
        var sql = "select id, student_id, discipline_id, teacher_id, grade, date from grade";
        List<Grade> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rowToGrade(rs)); // преобразуем каждую строку в объект Grade
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Grade findById(int id) {
        var sql = "select id, student_id, discipline_id, teacher_id, grade, date from grade where id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rowToGrade(rs);
                return null; // запись не найдена
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Grade update(Grade grade) {
        // снова полная валидация перед обновлением
        if (grade.getId() == null) throw new IllegalArgumentException("ID оценки обязателен для обновления");
        if (grade.getStudentId() == null) throw new IllegalArgumentException("ID студента обязателен");
        if (grade.getDisciplineId() == null) throw new IllegalArgumentException("ID дисциплины обязателен");
        if (grade.getTeacherId() == null) throw new IllegalArgumentException("ID преподавателя обязателен");
        if (grade.getGrade() == null) throw new IllegalArgumentException("Оценка обязательна");
        if (grade.getGrade() < 2 || grade.getGrade() > 5) throw new IllegalArgumentException("Оценка должна быть от 2 до 5");
        if (grade.getDate() == null) throw new IllegalArgumentException("Дата обязательна");

        var sql = "update grade set student_id=?, discipline_id=?, teacher_id=?, grade=?, date=? where id=?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setGradeParams(ps, grade);
            ps.setInt(6, grade.getId());
            int updated = ps.executeUpdate(); // количество обновлённых строк
            if (updated == 0) return null;    // если ничего не обновлено (id не существует)
            return grade;
        } catch (SQLException e) {
            // снова обрабатываем возможное нарушение уникальности
            if (e.getErrorCode() == 23505 || e.getMessage().contains("unique_student_discipline_date")) {
                throw new IllegalArgumentException("Оценка для этого студента по данной дисциплине за эту дату уже существует");
            }
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean delete(int id) {
        var sql = "delete from grade where id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0; // true если удаление произошло
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Grade> findByStudentId(int studentId) {
        var sql = "select id, student_id, discipline_id, teacher_id, grade, date from grade where student_id = ?";
        List<Grade> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(rowToGrade(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Grade> findByDisciplineId(int disciplineId) {
        var sql = "select id, student_id, discipline_id, teacher_id, grade, date from grade where discipline_id = ?";
        List<Grade> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, disciplineId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(rowToGrade(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Map<String, Object>> findFailingGradesWithDetails() {
        var sql = """
            select s.fio as student_name,
                   d.name as discipline_name,
                   t.fio as teacher_name,
                   g.grade,
                   g.date
            from grade g
            join student s on g.student_id = s.id
            join discipline d on g.discipline_id = d.id
            join teacher t on g.teacher_id = t.id
            where g.grade < 3   -- только двойки (2)
            """;
        List<Map<String, Object>> result = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("student_name", rs.getString("student_name"));
                row.put("discipline_name", rs.getString("discipline_name"));
                row.put("teacher_name", rs.getString("teacher_name"));
                row.put("grade", rs.getInt("grade"));
                row.put("date", rs.getDate("date") == null ? null : rs.getDate("date").toString());
                result.add(row);
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Map<String, Object>> findAverageGradesByDiscipline() {
        var sql = """
            select d.id as discipline_id, d.name as discipline_name, avg(g.grade) as avg_grade
            from discipline d
            left join grade g on d.id = g.discipline_id
            group by d.id, d.name
            """;
        List<Map<String, Object>> result = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("discipline_id", rs.getInt("discipline_id"));
                row.put("discipline_name", rs.getString("discipline_name"));
                row.put("avg_grade", rs.getDouble("avg_grade"));
                result.add(row);
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}