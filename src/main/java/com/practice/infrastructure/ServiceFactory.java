package com.practice.infrastructure;

import com.practice.application.CreateTaskUseCase;
import com.practice.application.DeleteTaskUseCase;
import com.practice.application.GetTaskUseCase;
import com.practice.application.UpdateTaskStatusUseCase;
import com.practice.infrastructure.persistence.DatabaseConfig;
import com.practice.infrastructure.persistence.JdbcTaskRepository;

public class ServiceFactory {

    private static final String URL = DatabaseConfig.getInstance().getUrl();

    private static final JdbcTaskRepository REPOSITORY = new JdbcTaskRepository(URL);

    public static CreateTaskUseCase getCreateTaskUseCase() {
        return new CreateTaskUseCase(REPOSITORY);
    }

    public static GetTaskUseCase getGetTaskUseCase() {
        return new GetTaskUseCase(REPOSITORY);
    }

    public static UpdateTaskStatusUseCase getUpdateTaskStatusUseCase() {
        return new UpdateTaskStatusUseCase(REPOSITORY);
    }

    public static DeleteTaskUseCase getDeleteTaskUseCase() {
        return new DeleteTaskUseCase(REPOSITORY);
    }

    public static void initDatabase() {
        REPOSITORY.createTables();
    }
}