package com.practice.application;

import javax.management.RuntimeErrorException;

import com.practice.domain.model.Task;
import com.practice.domain.repository.TaskRepository;

public class UpdateTaskStatusUseCase {

    TaskRepository repository;

    public UpdateTaskStatusUseCase(TaskRepository repository) {
        this.repository = repository;
    }

    public void updateTaskStatus(Long id) {
        repository.updateTask(id);
    }
}
