package com.practice.application;

import com.practice.domain.repository.TaskRepository;

public class DeleteTaskUseCase {
    TaskRepository repository;

    public DeleteTaskUseCase(TaskRepository repository) {
        this.repository = repository;
    }

    public void deleteTask(Long id) {
        repository.deleteTask(id);
        System.out.println("TASK_DELETED");
    }
}
