package com.medicart.dao;

import com.medicart.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Shared JDBC CRUD implementation. Table and column names are fixed by each service. */
public class CrudRepository<T> {
    @FunctionalInterface
    public interface Binder<T> {
        void bind(PreparedStatement statement, T value) throws SQLException;
    }

    @FunctionalInterface
    public interface Mapper<T> {
        T map(ResultSet result) throws SQLException;
    }

    private final String table;
    private final String idColumn;
    private final String columns;
    private final String insertMarks;
    private final String updateSet;
    private final Binder<T> insertBinder;
    private final Binder<T> updateBinder;
    private final Mapper<T> mapper;

    public CrudRepository(String table, String idColumn, String columns,
                          String insertMarks, String updateSet,
                          Binder<T> insertBinder, Binder<T> updateBinder, Mapper<T> mapper) {
        this.table = table;
        this.idColumn = idColumn;
        this.columns = columns;
        this.insertMarks = insertMarks;
        this.updateSet = updateSet;
        this.insertBinder = insertBinder;
        this.updateBinder = updateBinder;
        this.mapper = mapper;
    }

    public T add(T value) {
        String sql = "INSERT INTO " + table + " (" + columns + ") VALUES (" + insertMarks + ")";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            insertBinder.bind(statement, value);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) setGeneratedId(value, keys.getInt(1));
            }
            return value;
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to insert into " + table, exception);
        }
    }

    protected void setGeneratedId(T value, int id) { }

    public T update(T value, int id) {
        String sql = "UPDATE " + table + " SET " + updateSet + " WHERE " + idColumn + "=?";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            updateBinder.bind(statement, value);
            statement.setInt(parameterCount(updateSet) + 1, id);
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException(table + " record not found: " + id);
            }
            return value;
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to update " + table, exception);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM " + table + " WHERE " + idColumn + "=?";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException(table + " record not found: " + id);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to delete from " + table, exception);
        }
    }

    public Optional<T> find(int id) {
        String sql = "SELECT * FROM " + table + " WHERE " + idColumn + "=?";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(mapper.map(result)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to read " + table, exception);
        }
    }

    public List<T> findAll() {
        String sql = "SELECT * FROM " + table;
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            List<T> values = new ArrayList<>();
            while (result.next()) values.add(mapper.map(result));
            return values;
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to list " + table, exception);
        }
    }

    private int parameterCount(String assignments) {
        return assignments.isBlank() ? 0 : assignments.split(",").length;
    }
}
