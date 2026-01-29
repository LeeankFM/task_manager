package com.practice.application;

import com.practice.domain.model.Task;
import com.practice.domain.repository.TaskRepository;

public class CreateTaskUseCase {
    TaskRepository repository;

    public CreateTaskUseCase(TaskRepository repository) {
        this.repository = repository;
    }

    public Task createTask(String title, String description) {
        return repository.save(new Task(title, description));
    }
}
