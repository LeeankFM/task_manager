package com.practice.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;

class DatabaseConfigTest {

    @Test
    void isASingleton() {
        assertSame(DatabaseConfig.getInstance(), DatabaseConfig.getInstance());
    }

    @Test
    void systemPropertyWinsOverEnvironment() {
        assertEquals(Path.of("prop.db"), DatabaseConfig.resolvePath("prop.db", "env.db", "/home/ana"));
    }

    @Test
    void environmentVariableIsUsedWhenNoProperty() {
        assertEquals(Path.of("env.db"), DatabaseConfig.resolvePath(null, "env.db", "/home/ana"));
        assertEquals(Path.of("env.db"), DatabaseConfig.resolvePath("  ", "env.db", "/home/ana"));
    }

    @Test
    void defaultsToHiddenFolderInUserHome() {
        assertEquals(Path.of("/home/ana", ".task-manager", "tasks.db"), DatabaseConfig.resolvePath(null, null, "/home/ana"));
    }

    @Test
    void urlIsJdbcSqlite() {
        assertTrue(DatabaseConfig.getInstance().getUrl().startsWith("jdbc:sqlite:"));
    }
}
