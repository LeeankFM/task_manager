package com.practice.application;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import com.practice.domain.model.Task;
import com.practice.domain.repository.TaskRepository;

/**
 * Lista las tareas en el orden en que conviene atacarlas: pendientes primero, luego por
 * prioridad, después las que vencen antes y, a igualdad, las más antiguas.
 */
public class ListTasksUseCase {

    public enum Filter { PENDING, COMPLETED, OVERDUE, ALL }

    static final Comparator<Task> WORK_ORDER = Comparator
            .comparing(Task::isCompleted)
            .thenComparing(Task::getPriority)
            .thenComparing(Task::getDueDate, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(Task::getCreatedAt)
            .thenComparing(Task::getId, Comparator.nullsLast(Comparator.naturalOrder()));

    private final TaskRepository repository;
    private final Clock clock;

    public ListTasksUseCase(TaskRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public List<Task> list(Filter filter) {
        LocalDate today = LocalDate.now(clock);
        return repository.findAll().stream()
                .filter(task -> switch (filter) {
                    case PENDING -> !task.isCompleted();
                    case COMPLETED -> task.isCompleted();
                    case OVERDUE -> task.isOverdue(today);
                    case ALL -> true;
                })
                .sorted(WORK_ORDER)
                .toList();
    }
}
