package com.practice.application;

import com.practice.domain.exception.TaskNotFoundException;
import com.practice.domain.model.Task;
import com.practice.domain.repository.TaskRepository;

/** Marca una tarea como hecha o la vuelve a abrir. */
public class UpdateTaskStatusUseCase {

    private final TaskRepository repository;

    public UpdateTaskStatusUseCase(TaskRepository repository) {
        this.repository = repository;
    }

    public Task complete(long id) {
        Task task = find(id);
        task.complete();
        repository.update(task);
        return task;
    }

    public Task reopen(long id) {
        Task task = find(id);
        task.reopen();
        repository.update(task);
        return task;
    }

    private Task find(long id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }
}
