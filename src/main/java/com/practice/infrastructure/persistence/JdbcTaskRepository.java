package com.practice.infrastructure.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.practice.domain.model.Priority;
import com.practice.domain.model.Task;
import com.practice.domain.repository.TaskRepository;

/**
 * Adaptador de salida: guarda las tareas en SQLite con JDBC y SQL escrito a mano.
 * Todas las consultas usan {@link PreparedStatement} (nada de concatenar valores en el SQL).
 */
public class JdbcTaskRepository implements TaskRepository {

    private static final String COLUMNS = "id, title, description, priority, due_date, completed, created_at";

    private final String url;

    public JdbcTaskRepository(String url) {
        this.url = url;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }

    /**
     * Crea la tabla si no existe y migra bases antiguas (de la primera versión, que solo tenía
     * título, descripción y completada) añadiendo las columnas nuevas sin perder datos.
     */
    public void createTables() {
        String create = """
                CREATE TABLE IF NOT EXISTS tasks (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    title       TEXT    NOT NULL,
                    description TEXT,
                    priority    TEXT    NOT NULL DEFAULT 'MEDIUM',
                    due_date    TEXT,
                    completed   INTEGER NOT NULL DEFAULT 0,
                    created_at  TEXT
                )
                """;
        try (Connection con = connect(); Statement stmt = con.createStatement()) {
            stmt.execute(create);
            Set<String> existing = new HashSet<>();
            try (ResultSet rs = stmt.executeQuery("PRAGMA table_info(tasks)")) {
                while (rs.next()) {
                    existing.add(rs.getString("name"));
                }
            }
            if (!existing.contains("priority")) {
                stmt.execute("ALTER TABLE tasks ADD COLUMN priority TEXT NOT NULL DEFAULT 'MEDIUM'");
            }
            if (!existing.contains("due_date")) {
                stmt.execute("ALTER TABLE tasks ADD COLUMN due_date TEXT");
            }
            if (!existing.contains("created_at")) {
                stmt.execute("ALTER TABLE tasks ADD COLUMN created_at TEXT");
            }
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo preparar la base de datos", e);
        }
    }

    @Override
    public Task save(Task task) {
        String sql = "INSERT INTO tasks (title, description, priority, due_date, completed, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = connect();
                PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(stmt, task);
            stmt.setString(6, task.getCreatedAt().toString());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("SQLite no devolvió el id generado");
                }
                task.assignId(keys.getLong(1));
            }
            return task;
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo guardar la tarea '" + task.getTitle() + "'", e);
        }
    }

    @Override
    public void update(Task task) {
        String sql = "UPDATE tasks SET title = ?, description = ?, priority = ?, due_date = ?, completed = ? "
                + "WHERE id = ?";
        try (Connection con = connect(); PreparedStatement stmt = con.prepareStatement(sql)) {
            bind(stmt, task);
            stmt.setLong(6, task.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo actualizar la tarea #" + task.getId(), e);
        }
    }

    @Override
    public Optional<Task> findById(long id) {
        String sql = "SELECT " + COLUMNS + " FROM tasks WHERE id = ?";
        try (Connection con = connect(); PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo buscar la tarea #" + id, e);
        }
    }

    @Override
    public List<Task> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM tasks ORDER BY id";
        try (Connection con = connect();
                PreparedStatement stmt = con.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            List<Task> tasks = new ArrayList<>();
            while (rs.next()) {
                tasks.add(map(rs));
            }
            return tasks;
        } catch (SQLException e) {
            throw new PersistenceException("No se pudieron leer las tareas", e);
        }
    }

    @Override
    public boolean deleteById(long id) {
        try (Connection con = connect(); PreparedStatement stmt = con.prepareStatement("DELETE FROM tasks WHERE id = ?")) {
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo borrar la tarea #" + id, e);
        }
    }

    /** Rellena los 5 primeros parámetros comunes a INSERT y UPDATE. */
    private static void bind(PreparedStatement stmt, Task task) throws SQLException {
        stmt.setString(1, task.getTitle());
        if (task.getDescription() == null) {
            stmt.setNull(2, Types.VARCHAR);
        } else {
            stmt.setString(2, task.getDescription());
        }
        stmt.setString(3, task.getPriority().name());
        if (task.getDueDate() == null) {
            stmt.setNull(4, Types.VARCHAR);
        } else {
            stmt.setString(4, task.getDueDate().toString());
        }
        stmt.setBoolean(5, task.isCompleted());
    }

    private static Task map(ResultSet rs) throws SQLException {
        String due = rs.getString("due_date");
        String created = rs.getString("created_at");
        return Task.restore(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getString("description"),
                Priority.valueOf(rs.getString("priority")),
                due == null ? null : LocalDate.parse(due),
                rs.getBoolean("completed"),
                created == null ? null : LocalDateTime.parse(created));
    }
}
