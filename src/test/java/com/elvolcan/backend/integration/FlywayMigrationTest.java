package com.elvolcan.backend.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.UUID;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;

class FlywayMigrationTest {

    @Test
    void migraDesdeUnaBaseVaciaEnModoMySql() throws Exception {
        String database = "flyway_" + UUID.randomUUID().toString().replace("-", "");
        String url = "jdbc:h2:mem:" + database + ";MODE=MySQL;DB_CLOSE_DELAY=-1";

        Flyway flyway = Flyway.configure()
                .dataSource(url, "sa", "")
                .locations("classpath:db/migration")
                .load();

        assertEquals(4, flyway.migrate().migrationsExecuted);

        try (Connection connection = DriverManager.getConnection(url, "sa", "");
                Statement statement = connection.createStatement()) {
            assertEquals(5, count(statement, "SELECT COUNT(*) FROM clientes"));
            assertEquals(5, count(statement, "SELECT COUNT(*) FROM productos"));
            assertEquals(5, count(statement, "SELECT COUNT(*) FROM pedidos"));
            assertEquals(0, count(statement, "SELECT COUNT(*) FROM tokens_renovacion"));
        }
    }

    private int count(Statement statement, String sql) throws Exception {
        try (ResultSet result = statement.executeQuery(sql)) {
            result.next();
            return result.getInt(1);
        }
    }
}
