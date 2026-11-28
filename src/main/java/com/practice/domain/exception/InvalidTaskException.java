package com.practice.domain.exception;

/** Se intentó crear o modificar una tarea rompiendo una regla del dominio. */
public class InvalidTaskException extends RuntimeException {
    public InvalidTaskException(String message) {
        super(message);
    }
}
