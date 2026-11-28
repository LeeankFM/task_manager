package com.practice.support;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import com.practice.domain.model.Task;
import com.practice.domain.repository.TaskRepository;

/**
 * Repositorio falso en memoria. Gracias al puerto {@link TaskRepository}, los casos de uso se
 * prueban sin SQLite: rápido y sin archivos. Cuenta las escrituras para comprobar efectos.
 */
public class InMemoryTaskRepository implements TaskRepository {

    private final Map<Long, Task> tasks = new LinkedHashMap<>();
    private final AtomicLong sequence = new AtomicLong();
    public int updates;

    @Override
    public Task save(Task task) {
        task.assignId(sequence.incrementAndGet());
        tasks.put(task.getId(), task);
        return task;
    }

    @Override
    public void update(Task task) {
        updates++;
        tasks.put(task.getId(), task);
    }

    @Override
    public Optional<Task> findById(long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public List<Task> findAll() {
        return new ArrayList<>(tasks.values());
    }

    @Override
    public boolean deleteById(long id) {
        return tasks.remove(id) != null;
    }
}
