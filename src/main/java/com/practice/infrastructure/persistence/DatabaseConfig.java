package com.practice.infrastructure.persistence;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Singleton con la configuración de la base de datos.
 *
 * <p>Usa el idiom "holder": la JVM crea la instancia una sola vez y de forma segura entre hilos,
 * sin {@code synchronized}. La ruta se puede cambiar con la variable de entorno {@code TASKS_DB}
 * o la propiedad {@code -Dtasks.db=...}; por defecto vive en {@code ~/.task-manager/tasks.db},
 * así las tareas no dependen de la carpeta desde la que se ejecute el programa.
 */
public final class DatabaseConfig {

    static final String ENV_VAR = "TASKS_DB";
    static final String PROPERTY = "tasks.db";

    private final Path dbPath;

    private DatabaseConfig(Path dbPath) {
        this.dbPath = dbPath;
    }

    private static final class Holder {
        private static final DatabaseConfig INSTANCE = new DatabaseConfig(resolvePath(
                System.getProperty(PROPERTY), System.getenv(ENV_VAR), System.getProperty("user.home")));
    }

    public static DatabaseConfig getInstance() {
        return Holder.INSTANCE;
    }

    /** Prioridad: propiedad del sistema, variable de entorno y, si no hay ninguna, la carpeta del usuario. */
    static Path resolvePath(String property, String env, String userHome) {
        if (property != null && !property.isBlank()) {
            return Path.of(property);
        }
        if (env != null && !env.isBlank()) {
            return Path.of(env);
        }
        return Path.of(userHome, ".task-manager", "tasks.db");
    }

    public Path getDbPath() {
        return dbPath;
    }

    /** URL JDBC; crea la carpeta contenedora si hace falta. */
    public String getUrl() {
        try {
            Path parent = dbPath.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (java.io.IOException e) {
            throw new PersistenceException("No se pudo crear la carpeta " + dbPath.getParent(), e);
        }
        return "jdbc:sqlite:" + dbPath;
    }
}
