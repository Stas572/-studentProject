package com.example.students.repository;

import com.example.students.entity.Discipline;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
// jdbc реализация репозитория для дисциплин
public class JdbcDisciplineRepository implements DisciplineRepository {

    private final DataSource dataSource;

    public JdbcDisciplineRepository(DataSource dataSource) {
        this.dataSource = dataSource; // получаем источник соединений с базой
    }

    @Override
    public Discipline create(Discipline discipline) {
        // проверяем, что название не пустое, иначе выбрасываем исключение
        if (discipline.getName() == null || discipline.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Название дисциплины не может быть пустым");
        }

        // sql запрос на вставку новой дисциплины
        var sql = "insert into discipline(name, description) values(?,?)";
        // используем try-with-resources для автоматического закрытия connection, preparedStatement
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // устанавливаем параметры запроса
            ps.setString(1, discipline.getName());
            ps.setString(2, discipline.getDescription());
            ps.executeUpdate(); // выполняем вставку
            // получаем сгенерированный базой id
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) discipline.setId(rs.getInt(1));
            }
            return discipline;
        } catch (SQLException e) {
            // любая sql ошибка преобразуется в runtime исключение
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Discipline> findAll() {
        var sql = "select id, name, description from discipline";
        List<Discipline> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            // перебираем все строки результата
            while (rs.next()) {
                list.add(new Discipline(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description")
                ));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Discipline findById(int id) {
        var sql = "select id, name, description from discipline where id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id); // подставляем id в запрос
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // если запись найдена, создаём объект Discipline
                    return new Discipline(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("description")
                    );
                }
                return null; // запись не найдена
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Discipline update(Discipline discipline) {
        // снова проверяем название, чтобы не обновить на пустое
        if (discipline.getName() == null || discipline.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Название дисциплины не может быть пустым");
        }

        var sql = "update discipline set name = ?, description = ? where id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, discipline.getName());
            ps.setString(2, discipline.getDescription());
            ps.setInt(3, discipline.getId());
            int updated = ps.executeUpdate(); // количество обновлённых строк
            if (updated == 0) return null; // если ничего не обновлено (id не существует)
            return discipline;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean delete(int id) {
        var sql = "delete from discipline where id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int deleted = ps.executeUpdate(); // количество удалённых строк
            return deleted > 0; // true если удаление произошло
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Discipline> findByName(String name) {
        // регистронезависимый поиск через приведение обоих частей к нижнему регистру
        var sql = "select id, name, description from discipline where lower(name) like lower(?)";
        List<Discipline> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // добавляем символы % для поиска по подстроке
            ps.setString(1, "%" + name + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Discipline(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("description")
                    ));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}