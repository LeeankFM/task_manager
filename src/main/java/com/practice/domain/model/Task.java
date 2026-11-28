package com.practice.domain.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

import com.practice.domain.exception.InvalidTaskException;

/**
 * Una tarea o idea pendiente. Protege sus propias reglas: el título es obligatorio y
 * el estado solo cambia con {@link #complete()} y {@link #reopen()}.
 */
public class Task {

    public static final int MAX_TITLE_LENGTH = 120;

    private Long id;
    private String title;
    private String description;
    private Priority priority;
    private LocalDate dueDate;
    private boolean completed;
    private final LocalDateTime createdAt;

    /** Crea una tarea nueva, pendiente y sin id (lo asigna el repositorio al guardarla). */
    public Task(String title, String description, Priority priority, LocalDate dueDate) {
        this(null, title, description, priority, dueDate, false, LocalDateTime.now());
    }

    public Task(String title, String description) {
        this(title, description, Priority.MEDIUM, null);
    }

    /** Reconstruye una tarea ya guardada (lo usan los repositorios). */
    public static Task restore(Long id, String title, String description, Priority priority,
            LocalDate dueDate, boolean completed, LocalDateTime createdAt) {
        return new Task(id, title, description, priority, dueDate, completed, createdAt);
    }

    private Task(Long id, String title, String description, Priority priority, LocalDate dueDate,
            boolean completed, LocalDateTime createdAt) {
        this.id = id;
        this.title = validTitle(title);
        this.description = description == null || description.isBlank() ? null : description.strip();
        this.priority = priority == null ? Priority.MEDIUM : priority;
        this.dueDate = dueDate;
        this.completed = completed;
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
    }

    private static String validTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new InvalidTaskException("El título es obligatorio");
        }
        String clean = title.strip();
        if (clean.length() > MAX_TITLE_LENGTH) {
            throw new InvalidTaskException("El título admite como máximo " + MAX_TITLE_LENGTH + " caracteres");
        }
        return clean;
    }

    public void complete() {
        this.completed = true;
    }

    public void reopen() {
        this.completed = false;
    }

    public void rename(String newTitle) {
        this.title = validTitle(newTitle);
    }

    public void changePriority(Priority newPriority) {
        this.priority = Objects.requireNonNull(newPriority, "priority");
    }

    public void reschedule(LocalDate newDueDate) {
        this.dueDate = newDueDate;
    }

    /** Vencida: pendiente y con fecha límite anterior a hoy. */
    public boolean isOverdue(LocalDate today) {
        return !completed && dueDate != null && dueDate.isBefore(today);
    }

    /** Solo el repositorio asigna el id, una vez, al guardar. */
    public void assignId(Long newId) {
        if (this.id != null) {
            throw new IllegalStateException("La tarea ya tiene id " + this.id);
        }
        this.id = newId;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Priority getPriority() {
        return priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public boolean isCompleted() {
        return completed;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "Task{id=" + id + ", title='" + title + "', priority=" + priority + ", completed=" + completed + "}";
    }
}
