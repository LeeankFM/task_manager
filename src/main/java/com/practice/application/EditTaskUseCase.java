package com.practice.application;

import java.time.LocalDate;

import com.practice.domain.exception.TaskNotFoundException;
import com.practice.domain.model.Priority;
import com.practice.domain.model.Task;
import com.practice.domain.repository.TaskRepository;

/** Cambia el título, la prioridad o la fecha límite de una tarea existente. */
public class EditTaskUseCase {

    private final TaskRepository repository;

    public EditTaskUseCase(TaskRepository repository) {
        this.repository = repository;
    }

    public Task rename(long id, String title) {
        Task task = find(id);
        task.rename(title);
        repository.update(task);
        return task;
    }

    public Task changePriority(long id, Priority priority) {
        Task task = find(id);
        task.changePriority(priority);
        repository.update(task);
        return task;
    }

    /** {@code dueDate} nulo quita la fecha límite. */
    public Task reschedule(long id, LocalDate dueDate) {
        Task task = find(id);
        task.reschedule(dueDate);
        repository.update(task);
        return task;
    }

    private Task find(long id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }
}
