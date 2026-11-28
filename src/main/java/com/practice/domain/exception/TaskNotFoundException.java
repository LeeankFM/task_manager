package com.practice.domain.exception;

/** No existe ninguna tarea con el id pedido. */
public class TaskNotFoundException extends RuntimeException {
    private final long taskId;

    public TaskNotFoundException(long taskId) {
        super("No existe la tarea #" + taskId);
        this.taskId = taskId;
    }

    public long getTaskId() {
        return taskId;
    }
}
