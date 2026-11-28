package com.practice.infrastructure;

import java.time.Clock;

import com.practice.application.CreateTaskUseCase;
import com.practice.application.DeleteTaskUseCase;
import com.practice.application.EditTaskUseCase;
import com.practice.application.GetTaskUseCase;
import com.practice.application.ListTasksUseCase;
import com.practice.application.UpdateTaskStatusUseCase;
import com.practice.domain.repository.TaskRepository;
import com.practice.infrastructure.persistence.DatabaseConfig;
import com.practice.infrastructure.persistence.JdbcTaskRepository;

/**
 * Patrón Factory y raíz de composición: el único sitio que conoce las clases concretas.
 * Monta los casos de uso sobre el repositorio que reciba (SQLite en la app, memoria en los tests).
 */
public final class ServiceFactory {

    private final TaskRepository repository;
    private final Clock clock;

    public ServiceFactory(TaskRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    /** Fábrica de la aplicación real: SQLite en la ruta de {@link DatabaseConfig}. */
    public static ServiceFactory sqlite() {
        JdbcTaskRepository repository = new JdbcTaskRepository(DatabaseConfig.getInstance().getUrl());
        repository.createTables();
        return new ServiceFactory(repository, Clock.systemDefaultZone());
    }

    public CreateTaskUseCase createTask() {
        return new CreateTaskUseCase(repository);
    }

    public GetTaskUseCase getTask() {
        return new GetTaskUseCase(repository);
    }

    public ListTasksUseCase listTasks() {
        return new ListTasksUseCase(repository, clock);
    }

    public UpdateTaskStatusUseCase updateStatus() {
        return new UpdateTaskStatusUseCase(repository);
    }

    public EditTaskUseCase editTask() {
        return new EditTaskUseCase(repository);
    }

    public DeleteTaskUseCase deleteTask() {
        return new DeleteTaskUseCase(repository);
    }

    public Clock clock() {
        return clock;
    }
}
