package com.practice.infrastructure.persistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.management.RuntimeErrorException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import com.practice.domain.model.Task;
import com.practice.domain.repository.TaskRepository;

public class JdbcTaskRepository implements TaskRepository {

    String url;

    public JdbcTaskRepository(String url) {
        this.url = url;
    }

    @Override
    public Task save(Task task) {
        String sql = """
                INSERT INTO tasks (title, description, completed)
                VALUES (?,?,?)
                """;

        try (Connection con = DriverManager.getConnection(url);
                PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, task.getTitle());
            stmt.setString(2, task.getDescription());
            stmt.setBoolean(3, task.getCompleted());
            stmt.executeUpdate();
            try (ResultSet generateKeys = stmt.getGeneratedKeys()) {
                if (generateKeys.next()) {
                    task.setId(generateKeys.getLong(1));
                }
            }
            return task;
        } catch (SQLException e) {
            throw new RuntimeException("Error guardando task", e);
        }
    }

    @Override
    public Optional<Task> findById(Long id) {
        String sql = """
                SELECT * FROM tasks WHERE id = ?
                """;
        try (Connection con = DriverManager.getConnection(url);
                PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    Task task = new Task(rs.getString("title"),
                            rs.getString("description"));
                    task.setId(rs.getLong("id"));
                    task.setCompleted(rs.getBoolean("completed"));
                    return Optional.of(task);
                }
                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error: " + e + " buscando el task con id: " + id);
        }
    }

    @Override
    public List<Task> findAll() {
        String sql = """
                SELECT * FROM tasks
                """;
        try (Connection con = DriverManager.getConnection(url);
                Statement stmt = con.createStatement()) {
            try (ResultSet rs = stmt.executeQuery(sql)) {
                List<Task> task = new ArrayList<>();
                while (rs.next()) {
                    Task item = new Task(rs.getString("title"),
                            rs.getString("description"));
                    item.setId(rs.getLong("id"));
                    item.setCompleted(rs.getBoolean("completed"));
                    task.add(item);
                }
                return task;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error: " + e + " buscando todos los tasks");
        }
    }

    @Override
    public void deleteTask(Long id) {
        String sql = """
                DELETE FROM tasks WHERE id = ?
                """;
        try (Connection con = DriverManager.getConnection(url);
                PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error: " + e + " al borrar el task con id: " + id);
        }
    }

    public void createTables() {
        String sql = """
                CREATE TABLE IF NOT EXISTS tasks (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    title TEXT NOT NULL,
                    description TEXT,
                    completed INTEGER DEFAULT 0
                    );
                """;

        try (Connection con = DriverManager.getConnection(url);
                Statement stmt = con.createStatement()) {
            stmt.execute(sql);
            System.out.println("Tablas creadas correctamente. ");

        } catch (SQLException e) {
            System.out.println("Error al crear las tablas: " + e.getMessage());
        }
    }

    @Override
    public void updateTask(Long id) {
        String sql = """
                UPDATE tasks SET completed = ? WHERE id = ?
                """;
        try (Connection con = DriverManager.getConnection(url);
                PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setBoolean(1, true);
            stmt.setLong(2, id);
            stmt.executeUpdate();
            System.out.println("Tarea actualizada correctamente");
        } catch (SQLException e) {
            System.out.println("Error: " + e + " al intentar actualizar la tarea con id: " + id);
        }
    }
}
