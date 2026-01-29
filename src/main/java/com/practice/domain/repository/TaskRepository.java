package com.practice.domain.repository;

import java.util.List;
import java.util.Optional;
import com.practice.domain.model.Task;

public interface TaskRepository {

    Task save(Task task);

    Optional<Task> findById(Long id);

    List<Task> findAll();

    void deleteTask(Long id);

    void updateTask(Long id);
}
