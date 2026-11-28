package com.practice.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.practice.domain.model.Priority;
import com.practice.domain.model.Task;

/** Pruebas de integración contra un SQLite real, en una carpeta temporal por test. */
class JdbcTaskRepositoryTest {

    @TempDir
    Path tmp;

    private String url;
    private JdbcTaskRepository repository;

    @BeforeEach
    void setUp() {
        url = "jdbc:sqlite:" + tmp.resolve("tasks.db");
        repository = new JdbcTaskRepository(url);
        repository.createTables();
    }

    @Test
    void savesAndFindsTaskWithAllFields() {
        Task saved = repository.save(new Task("Entrevista", "Repasar SOLID", Priority.HIGH, LocalDate.of(2026, 12, 1)));
        assertNotNull(saved.getId());

        Task found = repository.findById(saved.getId()).orElseThrow();
        assertEquals("Entrevista", found.getTitle());
        assertEquals("Repasar SOLID", found.getDescription());
        assertEquals(Priority.HIGH, found.getPriority());
        assertEquals(LocalDate.of(2026, 12, 1), found.getDueDate());
        assertFalse(found.isCompleted());
        assertEquals(saved.getCreatedAt(), found.getCreatedAt());
    }

    @Test
    void optionalFieldsCanBeEmpty() {
        Task saved = repository.save(new Task("Sin extras", null));
        Task found = repository.findById(saved.getId()).orElseThrow();
        assertNull(found.getDescription());
        assertNull(found.getDueDate());
    }

    @Test
    void updatePersistsEveryChange() {
        Task task = repository.save(new Task("Antes", null));
        task.rename("Después");
        task.complete();
        task.changePriority(Priority.LOW);
        task.reschedule(LocalDate.of(2027, 2, 2));
        repository.update(task);

        Task found = repository.findById(task.getId()).orElseThrow();
        assertEquals("Después", found.getTitle());
        assertTrue(found.isCompleted());
        assertEquals(Priority.LOW, found.getPriority());
        assertEquals(LocalDate.of(2027, 2, 2), found.getDueDate());
    }

    @Test
    void findAllReturnsTasksInInsertionOrder() {
        repository.save(new Task("Uno", null));
        repository.save(new Task("Dos", null));
        List<Task> all = repository.findAll();
        assertEquals(List.of("Uno", "Dos"), all.stream().map(Task::getTitle).toList());
    }

    @Test
    void deleteReportsWhetherSomethingWasDeleted() {
        Task task = repository.save(new Task("Borrar", null));
        assertTrue(repository.deleteById(task.getId()));
        assertFalse(repository.deleteById(task.getId()));
        assertTrue(repository.findById(task.getId()).isEmpty());
    }

    @Test
    void migratesDatabaseFromFirstVersionWithoutLosingTasks() throws Exception {
        String oldUrl = "jdbc:sqlite:" + tmp.resolve("v1.db");
        try (Connection con = DriverManager.getConnection(oldUrl); Statement st = con.createStatement()) {
            // esquema de la versión 1 del proyecto
            st.execute("CREATE TABLE tasks (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, "
                    + "description TEXT, completed INTEGER DEFAULT 0)");
            st.execute("INSERT INTO tasks (title, description, completed) VALUES ('Tarea antigua', 'v1', 1)");
        }

        JdbcTaskRepository migrated = new JdbcTaskRepository(oldUrl);
        migrated.createTables();
        migrated.createTables(); // idempotente

        Task old = migrated.findAll().get(0);
        assertEquals("Tarea antigua", old.getTitle());
        assertTrue(old.isCompleted());
        assertEquals(Priority.MEDIUM, old.getPriority());
        assertNotNull(old.getCreatedAt());
    }

    @Test
    void storageFailuresBecomePersistenceException() {
        JdbcTaskRepository broken = new JdbcTaskRepository("jdbc:sqlite:" + tmp.resolve("no/existe/carpeta/x.db"));
        assertThrows(PersistenceException.class, broken::findAll);
        assertThrows(PersistenceException.class, () -> broken.save(new Task("x", null)));
    }
}
