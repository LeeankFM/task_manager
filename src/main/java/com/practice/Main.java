package com.practice;

import java.util.List;
import java.util.Optional;

import com.practice.application.CreateTaskUseCase;
import com.practice.application.DeleteTaskUseCase;
import com.practice.application.GetTaskUseCase;
import com.practice.application.UpdateTaskStatusUseCase;
import com.practice.domain.model.Task;
import com.practice.infrastructure.ServiceFactory;

public class Main {

    public static void main(String[] args) {

        CreateTaskUseCase create = ServiceFactory.getCreateTaskUseCase();
        GetTaskUseCase get = ServiceFactory.getGetTaskUseCase();
        UpdateTaskStatusUseCase update = ServiceFactory.getUpdateTaskStatusUseCase();
        DeleteTaskUseCase delete = ServiceFactory.getDeleteTaskUseCase();

        ServiceFactory.initDatabase();
        create.createTask("Agua", "Tomar agua");
        List<Task> tasks = get.getAllTasks();
        tasks.forEach(item -> System.out.println(item.getTitle()));
        Optional<Task> optionalTask = get.getTask(tasks.get(0).getId());
        if (optionalTask.isPresent()) {
            System.out.println("Encontre la tarea: " + optionalTask.get().getDescription());
            System.out.println("antes del update: " + optionalTask.get().getCompleted());
            update.updateTaskStatus(optionalTask.get().getId());
            optionalTask = get.getTask(tasks.get(0).getId());
            System.out.println(optionalTask.get().getCompleted());
            delete.deleteTask(optionalTask.get().getId());
            tasks = get.getAllTasks();
            tasks.forEach(item -> System.out.println(item.getId()));
        }
    }
}
