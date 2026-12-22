package com.medicart.util;

import java.sql.Connection;
import java.sql.SQLException;

/** Shared database helper for connection checks and atomic service operations. */
public class DatabaseContext {
    public Connection getConnection() throws SQLException {
        return DBConnection.getConnection();
    }

    public void testConnection() throws SQLException {
        try (Connection connection = DBConnection.openConnection()) {
            if (!connection.isValid(5)) {
                throw new SQLException("Database connection validation failed.");
            }
        }
    }

    /** Runs all supplied SQL work on one fresh connection and commits or rolls back as a unit. */
    public <T> T inTransaction(SqlWork<T> work) throws SQLException {
        try (Connection connection = DBConnection.openConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                T result = work.execute(connection);
                connection.commit();
                return result;
            } catch (Exception exception) {
                connection.rollback();
                if (exception instanceof SQLException sqlException) throw sqlException;
                throw new SQLException("Transaction failed.", exception);
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        }
    }

    @FunctionalInterface
    public interface SqlWork<T> {
        T execute(Connection connection) throws Exception;
    }
}
