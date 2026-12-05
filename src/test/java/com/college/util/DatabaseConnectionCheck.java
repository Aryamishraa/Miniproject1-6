package com.college.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class DatabaseConnectionCheck {
    private static final String EXPECTED_DATABASE = "student_course_db";
    private static final Set<String> REQUIRED_TABLES = Set.of("students", "courses", "registrations");

    private DatabaseConnectionCheck() {}

    public static void main(String[] args) {
        try {
            verifyConnection();
            System.out.println("Database connection test PASSED: connected to student_course_db; required tables exist.");
        } catch (SQLException e) {
            String state = e.getSQLState() == null ? "" : " (SQLState " + e.getSQLState() + ")";
            System.err.println("Database connection test FAILED" + state
                    + ". Check that MySQL is running and DB_URL, DB_USER, DB_PASSWORD, and the schema are correct.");
            System.exit(1);
        } catch (IllegalStateException e) {
            System.err.println("Database connection test FAILED: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void verifyConnection() throws SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            String selectedDatabase;
            try (PreparedStatement statement = connection.prepareStatement("SELECT DATABASE()");
                 ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) throw new SQLException("Database selection query returned no result.");
                selectedDatabase = resultSet.getString(1);
            }

            if (!EXPECTED_DATABASE.equalsIgnoreCase(selectedDatabase)) {
                throw new IllegalStateException("Expected database " + EXPECTED_DATABASE + " but selected "
                        + selectedDatabase + ".");
            }

            Set<String> existingTables = new HashSet<>();
            String sql = "SELECT table_name FROM information_schema.tables "
                    + "WHERE table_schema = DATABASE() AND table_type = 'BASE TABLE' "
                    + "AND table_name IN (?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                int index = 1;
                for (String table : REQUIRED_TABLES) statement.setString(index++, table);
                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) existingTables.add(resultSet.getString(1).toLowerCase(Locale.ROOT));
                }
            }

            Set<String> missingTables = new HashSet<>(REQUIRED_TABLES);
            missingTables.removeAll(existingTables);
            if (!missingTables.isEmpty()) {
                throw new IllegalStateException("Missing required tables: " + String.join(", ", missingTables) + ".");
            }
        }
    }
}
