package com.practice.application;

import com.practice.domain.exception.TaskNotFoundException;
import com.practice.domain.model.Task;
import com.practice.domain.repository.TaskRepository;

/** Consulta una tarea por id; si no existe, lo dice con una excepción del dominio. */
public class GetTaskUseCase {

    private final TaskRepository repository;

    public GetTaskUseCase(TaskRepository repository) {
        this.repository = repository;
    }

    public Task get(long id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }
}
