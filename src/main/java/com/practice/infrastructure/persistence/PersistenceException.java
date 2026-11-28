package com.practice.infrastructure.persistence;

/** Falló el acceso a la base de datos. Envuelve la {@link java.sql.SQLException} original. */
public class PersistenceException extends RuntimeException {
    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
