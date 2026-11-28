package com.practice.application;

import java.time.LocalDate;

import com.practice.domain.model.Priority;
import com.practice.domain.model.Task;
import com.practice.domain.repository.TaskRepository;

/** Anota una tarea o idea nueva. Las reglas (título obligatorio...) las valida {@link Task}. */
public class CreateTaskUseCase {

    private final TaskRepository repository;

    public CreateTaskUseCase(TaskRepository repository) {
        this.repository = repository;
    }

    public Task create(String title, String description, Priority priority, LocalDate dueDate) {
        return repository.save(new Task(title, description, priority, dueDate));
    }

    public Task create(String title) {
        return create(title, null, Priority.MEDIUM, null);
    }
}
