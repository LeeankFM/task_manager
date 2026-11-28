package com.practice.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.practice.domain.exception.InvalidTaskException;

class TaskTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 28);

    @Test
    void newTaskIsPendingWithMediumPriorityByDefault() {
        Task task = new Task("Leer sobre DDD", null);
        assertFalse(task.isCompleted());
        assertEquals(Priority.MEDIUM, task.getPriority());
        assertNull(task.getId());
        assertNull(task.getDueDate());
    }

    @Test
    void trimsTitleAndTreatsBlankDescriptionAsMissing() {
        Task task = new Task("  Idea  ", "   ");
        assertEquals("Idea", task.getTitle());
        assertNull(task.getDescription());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void rejectsMissingTitle(String title) {
        assertThrows(InvalidTaskException.class, () -> new Task(title, null));
    }

    @Test
    void rejectsTitleLongerThanLimit() {
        String longTitle = "x".repeat(Task.MAX_TITLE_LENGTH + 1);
        assertThrows(InvalidTaskException.class, () -> new Task(longTitle, null));
    }

    @Test
    void completeAndReopenChangeTheStatus() {
        Task task = new Task("Escribir README", null);
        task.complete();
        assertTrue(task.isCompleted());
        task.reopen();
        assertFalse(task.isCompleted());
    }

    @Test
    void renameValidatesTheNewTitle() {
        Task task = new Task("Viejo", null);
        task.rename("Nuevo");
        assertEquals("Nuevo", task.getTitle());
        assertThrows(InvalidTaskException.class, () -> task.rename(" "));
    }

    @Test
    void overdueOnlyWhenPendingAndPastDueDate() {
        Task late = new Task("Pagar", null, Priority.HIGH, TODAY.minusDays(1));
        Task dueToday = new Task("Hoy", null, Priority.HIGH, TODAY);
        Task noDate = new Task("Algún día", null);
        assertTrue(late.isOverdue(TODAY));
        assertFalse(dueToday.isOverdue(TODAY));
        assertFalse(noDate.isOverdue(TODAY));
        late.complete();
        assertFalse(late.isOverdue(TODAY), "una tarea hecha nunca está vencida");
    }

    @Test
    void idCanOnlyBeAssignedOnce() {
        Task task = new Task("Una", null);
        task.assignId(7L);
        assertEquals(7L, task.getId());
        assertThrows(IllegalStateException.class, () -> task.assignId(8L));
    }

    @Test
    void restoreKeepsStoredValues() {
        Task task = Task.restore(3L, "Guardada", "detalle", Priority.LOW, TODAY, true, null);
        assertEquals(3L, task.getId());
        assertEquals(Priority.LOW, task.getPriority());
        assertTrue(task.isCompleted());
        assertEquals(TODAY, task.getDueDate());
    }
}
