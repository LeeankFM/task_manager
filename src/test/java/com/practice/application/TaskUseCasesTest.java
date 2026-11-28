package com.practice.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.practice.domain.exception.InvalidTaskException;
import com.practice.domain.exception.TaskNotFoundException;
import com.practice.domain.model.Priority;
import com.practice.domain.model.Task;
import com.practice.support.InMemoryTaskRepository;

/** Casos de uso probados contra el repositorio en memoria: sin base de datos ni archivos. */
class TaskUseCasesTest {

    private InMemoryTaskRepository repository;
    private CreateTaskUseCase create;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTaskRepository();
        create = new CreateTaskUseCase(repository);
    }

    @Nested
    class Create {
        @Test
        void savesTaskAndAssignsId() {
            Task task = create.create("Preparar entrevista", "Repasar SOLID", Priority.HIGH, LocalDate.of(2026, 12, 1));
            assertNotNull(task.getId());
            assertEquals(1, repository.findAll().size());
            assertEquals(Priority.HIGH, repository.findById(task.getId()).orElseThrow().getPriority());
        }

        @Test
        void shortVersionUsesDefaults() {
            Task task = create.create("Solo el título");
            assertEquals(Priority.MEDIUM, task.getPriority());
            assertNull(task.getDueDate());
        }

        @Test
        void invalidTaskIsNotSaved() {
            assertThrows(InvalidTaskException.class, () -> create.create(" "));
            assertTrue(repository.findAll().isEmpty());
        }
    }

    @Nested
    class Get {
        @Test
        void returnsExistingTask() {
            Task saved = create.create("Buscarme");
            assertEquals("Buscarme", new GetTaskUseCase(repository).get(saved.getId()).getTitle());
        }

        @Test
        void unknownIdThrowsNotFound() {
            TaskNotFoundException e = assertThrows(TaskNotFoundException.class, () -> new GetTaskUseCase(repository).get(99));
            assertEquals(99, e.getTaskId());
        }
    }

    @Nested
    class Status {
        private UpdateTaskStatusUseCase status;

        @BeforeEach
        void setUp() {
            status = new UpdateTaskStatusUseCase(repository);
        }

        @Test
        void completeMarksTaskAsDoneAndPersists() {
            Task task = create.create("Terminar");
            status.complete(task.getId());
            assertTrue(repository.findById(task.getId()).orElseThrow().isCompleted());
            assertEquals(1, repository.updates);
        }

        @Test
        void reopenUndoesComplete() {
            Task task = create.create("Volver a abrir");
            status.complete(task.getId());
            status.reopen(task.getId());
            assertFalse(repository.findById(task.getId()).orElseThrow().isCompleted());
        }

        @Test
        void unknownIdThrowsAndWritesNothing() {
            assertThrows(TaskNotFoundException.class, () -> status.complete(42));
            assertThrows(TaskNotFoundException.class, () -> status.reopen(42));
            assertEquals(0, repository.updates);
        }
    }

    @Nested
    class Edit {
        private EditTaskUseCase edit;

        @BeforeEach
        void setUp() {
            edit = new EditTaskUseCase(repository);
        }

        @Test
        void renameChangesPriorityAndReschedule() {
            Task task = create.create("Borrador");
            edit.rename(task.getId(), "Versión final");
            edit.changePriority(task.getId(), Priority.LOW);
            edit.reschedule(task.getId(), LocalDate.of(2027, 1, 15));
            Task stored = repository.findById(task.getId()).orElseThrow();
            assertEquals("Versión final", stored.getTitle());
            assertEquals(Priority.LOW, stored.getPriority());
            assertEquals(LocalDate.of(2027, 1, 15), stored.getDueDate());
            assertEquals(3, repository.updates);
        }

        @Test
        void rescheduleWithNullRemovesDueDate() {
            Task task = create.create("Con fecha", null, Priority.MEDIUM, LocalDate.of(2026, 12, 24));
            edit.reschedule(task.getId(), null);
            assertNull(repository.findById(task.getId()).orElseThrow().getDueDate());
        }

        @Test
        void invalidRenameKeepsOldTitle() {
            Task task = create.create("Título bueno");
            assertThrows(InvalidTaskException.class, () -> edit.rename(task.getId(), ""));
            assertEquals("Título bueno", repository.findById(task.getId()).orElseThrow().getTitle());
            assertEquals(0, repository.updates);
        }

        @Test
        void unknownIdThrowsNotFound() {
            assertThrows(TaskNotFoundException.class, () -> edit.changePriority(5, Priority.HIGH));
        }
    }

    @Nested
    class Delete {
        @Test
        void removesExistingTask() {
            Task task = create.create("Borrarme");
            new DeleteTaskUseCase(repository).delete(task.getId());
            assertTrue(repository.findAll().isEmpty());
        }

        @Test
        void deletingUnknownIdIsAnError() {
            assertThrows(TaskNotFoundException.class, () -> new DeleteTaskUseCase(repository).delete(1));
        }
    }
}
