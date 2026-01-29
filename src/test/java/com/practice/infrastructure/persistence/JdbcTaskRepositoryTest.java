package com.practice.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.practice.domain.model.Task;
import com.practice.infrastructure.persistence.JdbcTaskRepository;

public class JdbcTaskRepositoryTest {
    private JdbcTaskRepository repository;

    @BeforeEach
    void setUp() {
        File dbFile = new File("test_tasks.db");
        if (dbFile.exists()) {
            dbFile.delete();
        }
        String url = "jdbc:sqlite:test_tasks.db";
        repository = new JdbcTaskRepository(url);
        repository.createTables();
    }

    @Test
    void shouldSaveAndFindTask() {
        Task task = new Task("Test", "Test task");
        Task savedTask = repository.save(task);
        Optional<Task> foundTask = repository.findById(savedTask.getId());

        assertTrue(foundTask.isPresent());
        assertEquals("Test", foundTask.get().getTitle());
    }
}
