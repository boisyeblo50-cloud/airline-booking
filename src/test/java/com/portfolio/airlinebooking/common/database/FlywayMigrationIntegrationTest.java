package com.portfolio.airlinebooking.common.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.portfolio.airlinebooking.support.AbstractIntegrationTest;

// Memastikan semua file migration Flyway benar-benar jalan di PostgreSQL.
class FlywayMigrationIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private DataSource dataSource;

    private int count(String sql) throws SQLException {
        try (Connection c = dataSource.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {
            r.next();
            return r.getInt(1);
        }
    }

    @Test
    void allMigrationsAreAppliedSuccessfully() throws SQLException {
        assertEquals(0, count("SELECT count(*) FROM flyway_schema_history WHERE success = false"));
        assertTrue(count("SELECT count(*) FROM flyway_schema_history "
                + "WHERE success = true AND version IS NOT NULL") >= 2);
    }

    @Test
    void expectedTablesExist() throws SQLException {
        assertEquals(2, count("SELECT count(*) FROM information_schema.tables "
                + "WHERE table_schema = 'public' AND table_name IN ('users', 'refresh_tokens')"));
    }
}