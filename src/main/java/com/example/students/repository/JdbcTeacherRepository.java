package com.example.students.repository;

import com.example.students.entity.Teacher;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class JdbcTeacherRepository implements TeacherRepository {

    private final DataSource dataSource;

    public JdbcTeacherRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Teacher create(Teacher teacher) {
        if (teacher.getFio() == null || teacher.getFio().trim().isEmpty()) {
            throw new IllegalArgumentException("ФИО преподавателя не может быть пустым");
        }
        if (teacher.getDepartment() == null || teacher.getDepartment().trim().isEmpty()) {
            throw new IllegalArgumentException("Кафедра не может быть пустой");
        }

        var sql = "insert into teacher(fio, department) values(?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, teacher.getFio());
            ps.setString(2, teacher.getDepartment());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) teacher.setId(rs.getInt(1));
            }
            return teacher;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Teacher> findAll() {
        var sql = "select id, fio, department from teacher";
        List<Teacher> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Teacher(
                        rs.getInt("id"),
                        rs.getString("fio"),
                        rs.getString("department")
                ));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Teacher findById(int id) {
        var sql = "select id, fio, department from teacher where id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Teacher(
                            rs.getInt("id"),
                            rs.getString("fio"),
                            rs.getString("department")
                    );
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Teacher update(Teacher teacher) {
        if (teacher.getFio() == null || teacher.getFio().trim().isEmpty()) {
            throw new IllegalArgumentException("ФИО преподавателя не может быть пустым");
        }
        if (teacher.getDepartment() == null || teacher.getDepartment().trim().isEmpty()) {
            throw new IllegalArgumentException("Кафедра не может быть пустой");
        }

        var sql = "update teacher set fio = ?, department = ? where id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, teacher.getFio());
            ps.setString(2, teacher.getDepartment());
            ps.setInt(3, teacher.getId());
            int updated = ps.executeUpdate();
            if (updated == 0) return null;
            return teacher;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean delete(int id) {
        var sql = "delete from teacher where id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Teacher> findByDepartment(String department) {
        var sql = "select id, fio, department from teacher where department = ?";
        List<Teacher> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, department);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Teacher(
                            rs.getInt("id"),
                            rs.getString("fio"),
                            rs.getString("department")
                    ));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Map<String, Object>> getTeacherWorkload() {
        var sql = """
            select t.id, t.fio, t.department, count(g.discipline_id) as discipline_count
            from teacher t
            left join grade g on t.id = g.teacher_id
            group by t.id, t.fio, t.department
            """;
        List<Map<String, Object>> result = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("teacher_id", rs.getInt("id"));
                row.put("fio", rs.getString("fio"));
                row.put("department", rs.getString("department"));
                row.put("discipline_count", rs.getLong("discipline_count"));
                result.add(row);
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}