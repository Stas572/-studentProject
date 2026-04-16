package com.example.students;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;

@TestConfiguration
public class TestDatabaseInitializer {
    @Bean
    public Object initializeTestDatabase(DataSource dataSource) {
        try (Connection c = dataSource.getConnection();
             Statement st = c.createStatement()) {
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return new Object();
    }
}