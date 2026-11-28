package com.practice.domain.repository;

import java.util.List;
import java.util.Optional;

import com.practice.domain.model.Task;

/**
 * Puerto de salida: lo que el dominio necesita para guardar tareas, sin saber cómo.
 * Hoy lo implementa {@code JdbcTaskRepository} (SQLite); en los tests, uno en memoria.
 */
public interface TaskRepository {

    /** Inserta una tarea nueva (sin id) y le asigna el id generado. */
    Task save(Task task);

    /** Guarda los cambios de una tarea existente. */
    void update(Task task);

    Optional<Task> findById(long id);

    List<Task> findAll();

    /** @return {@code true} si existía y se borró. */
    boolean deleteById(long id);
}
