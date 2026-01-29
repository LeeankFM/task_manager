package com.practice.infrastructure.persistence;

public class DatabaseConfig {

    private static DatabaseConfig instance;
    private final String url = "jdbc:sqlite:task_manager.db";

    private DatabaseConfig() {
    }

    public static DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }

    public String getUrl() {
        return url;
    }
}
