package com.practice.application;

import java.util.List;
import java.util.Optional;

import com.practice.domain.model.Task;
import com.practice.domain.repository.TaskRepository;

public class GetTaskUseCase {
    TaskRepository repository;

    public GetTaskUseCase(TaskRepository repository) {
        this.repository = repository;
    }

    public List<Task> getAllTasks() {
        return repository.findAll();
    }

    public Optional<Task> getTask(Long id) {
        return repository.findById(id);
    }
}
