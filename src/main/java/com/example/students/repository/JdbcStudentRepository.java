package com.example.students.repository;

import com.example.students.entity.Student;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class JdbcStudentRepository implements StudentRepository {

    private final DataSource dataSource;

    public JdbcStudentRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Student create(Student student) {
        // проверка на пустые обязательные поля
        if (student.getFio() == null || student.getFio().trim().isEmpty()) {
            throw new IllegalArgumentException("ФИО студента не может быть пустым");
        }
        if (student.getGroupName() == null || student.getGroupName().trim().isEmpty()) {
            throw new IllegalArgumentException("Группа не может быть пустой");
        }

        var sql = "insert into student(fio, group_name) values(?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, student.getFio());
            ps.setString(2, student.getGroupName());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) student.setId(rs.getInt(1));
            }
            return student;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Student> findAll() {
        var sql = "select id, fio, group_name from student";
        List<Student> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Student(
                        rs.getInt("id"),
                        rs.getString("fio"),
                        rs.getString("group_name")
                ));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Student findById(int id) {
        var sql = "select id, fio, group_name from student where id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Student(
                            rs.getInt("id"),
                            rs.getString("fio"),
                            rs.getString("group_name")
                    );
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Student update(Student student) {
        if (student.getFio() == null || student.getFio().trim().isEmpty()) {
            throw new IllegalArgumentException("ФИО студента не может быть пустым");
        }
        if (student.getGroupName() == null || student.getGroupName().trim().isEmpty()) {
            throw new IllegalArgumentException("Группа не может быть пустой");
        }

        var sql = "update student set fio = ?, group_name = ? where id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getFio());
            ps.setString(2, student.getGroupName());
            ps.setInt(3, student.getId());
            int updated = ps.executeUpdate();
            if (updated == 0) return null;
            return student;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean delete(int id) {
        var sql = "delete from student where id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Student> findByGroup(String groupName) {
        var sql = "select id, fio, group_name from student where group_name = ?";
        List<Student> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, groupName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Student(
                            rs.getInt("id"),
                            rs.getString("fio"),
                            rs.getString("group_name")
                    ));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}