package com.practice.application;

import com.practice.domain.exception.TaskNotFoundException;
import com.practice.domain.repository.TaskRepository;

/** Borra una tarea. Borrar una que no existe es un error, no un silencio. */
public class DeleteTaskUseCase {

    private final TaskRepository repository;

    public DeleteTaskUseCase(TaskRepository repository) {
        this.repository = repository;
    }

    public void delete(long id) {
        if (!repository.deleteById(id)) {
            throw new TaskNotFoundException(id);
        }
    }
}
