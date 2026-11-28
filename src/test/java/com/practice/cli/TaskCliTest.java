package com.practice.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.practice.domain.exception.InvalidTaskException;
import com.practice.domain.model.Priority;
import com.practice.domain.model.Task;
import com.practice.infrastructure.ServiceFactory;
import com.practice.support.Fixtures;
import com.practice.support.InMemoryTaskRepository;

class TaskCliTest {

    private InMemoryTaskRepository repository;
    private ByteArrayOutputStream outBytes;
    private ByteArrayOutputStream errBytes;
    private TaskCli cli;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTaskRepository();
        outBytes = new ByteArrayOutputStream();
        errBytes = new ByteArrayOutputStream();
        cli = new TaskCli(new ServiceFactory(repository, Fixtures.CLOCK),
                new PrintStream(outBytes, true, StandardCharsets.UTF_8),
                new PrintStream(errBytes, true, StandardCharsets.UTF_8));
    }

    private String out() {
        return outBytes.toString(StandardCharsets.UTF_8);
    }

    private String err() {
        return errBytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    void addWithOptionsSavesTheTask() {
        int code = cli.run("add", "Preparar", "entrevista", "-p", "alta", "-f", "+3", "-d", "Repasar SOLID");
        assertEquals(TaskCli.OK, code);
        Task task = repository.findById(1).orElseThrow();
        assertEquals("Preparar entrevista", task.getTitle());
        assertEquals(Priority.HIGH, task.getPriority());
        assertEquals(Fixtures.TODAY.plusDays(3), task.getDueDate());
        assertEquals("Repasar SOLID", task.getDescription());
        assertTrue(out().contains("Anotada #1"));
    }

    @Test
    void listShowsPendingTasksInWorkOrder() {
        cli.run("add", "Baja", "-p", "baja");
        cli.run("add", "Urgente", "-p", "alta", "-f", "hoy");
        outBytes.reset();
        cli.run("list");
        String output = out();
        assertTrue(output.indexOf("Urgente") < output.indexOf("Baja"), output);
        assertTrue(output.contains("· hoy"));
        assertTrue(output.contains("2 tarea(s)"));
    }

    @Test
    void listMarksOverdueTasks() {
        cli.run("add", "Pagar", "-f", "2026-11-20");
        outBytes.reset();
        cli.run("list", "--vencidas");
        assertTrue(out().contains("VENCIDA hace 8 días"), out());
    }

    @Test
    void emptyListSuggestsAddingSomething() {
        cli.run("list");
        assertTrue(out().contains("Nada pendiente"));
    }

    @Test
    void doneAndUndoToggleStatus() {
        cli.run("add", "Tarea");
        cli.run("done", "1");
        assertTrue(repository.findById(1).orElseThrow().isCompleted());
        cli.run("undo", "#1");
        assertFalse(repository.findById(1).orElseThrow().isCompleted());
    }

    @Test
    void editCommandsChangeTheTask() {
        cli.run("add", "Borrador");
        cli.run("prio", "1", "baja");
        cli.run("due", "1", "mañana");
        cli.run("rename", "1", "Versión", "final");
        Task task = repository.findById(1).orElseThrow();
        assertEquals(Priority.LOW, task.getPriority());
        assertEquals(Fixtures.TODAY.plusDays(1), task.getDueDate());
        assertEquals("Versión final", task.getTitle());

        cli.run("due", "1", "ninguna");
        assertEquals(null, repository.findById(1).orElseThrow().getDueDate());
    }

    @Test
    void showPrintsTheDetail() {
        cli.run("add", "Ver", "-d", "con detalle", "-f", "+10");
        outBytes.reset();
        cli.run("show", "1");
        assertTrue(out().contains("pendiente"));
        assertTrue(out().contains("con detalle"));
        assertTrue(out().contains("en 10 días"));
    }

    @Test
    void rmDeletesTheTask() {
        cli.run("add", "Fuera");
        assertEquals(TaskCli.OK, cli.run("rm", "1"));
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void unknownIdReturnsNotFoundCode() {
        assertEquals(TaskCli.NOT_FOUND, cli.run("done", "9"));
        assertTrue(err().contains("No existe la tarea #9"));
    }

    @Test
    void badInputReturnsUsageErrorWithAClearMessage() {
        assertEquals(TaskCli.USAGE_ERROR, cli.run("add"));
        assertTrue(err().contains("título es obligatorio"));
        assertEquals(TaskCli.USAGE_ERROR, cli.run("done", "abc"));
        assertEquals(TaskCli.USAGE_ERROR, cli.run("add", "x", "-p", "urgente"));
        assertEquals(TaskCli.USAGE_ERROR, cli.run("add", "x", "-f", "ayer-ish"));
        assertEquals(TaskCli.USAGE_ERROR, cli.run("add", "x", "-p"));
        assertEquals(TaskCli.USAGE_ERROR, cli.run("volar"));
        assertEquals(TaskCli.USAGE_ERROR, cli.run("list", "--raro"));
    }

    @Test
    void helpIsShownWithoutArgumentsOrOnRequest() {
        assertEquals(TaskCli.OK, cli.run());
        assertEquals(TaskCli.OK, cli.run("help"));
        assertTrue(out().contains("Uso: task"));
    }

    @Test
    void interactiveModeRunsCommandsUntilExit() throws Exception {
        String session = String.join("\n", "add \"Idea con espacios\" -p alta", "", "list", "add \"sin cerrar", "salir", "add nunca");
        cli.interactive(new BufferedReader(new StringReader(session)));
        assertEquals(1, repository.findAll().size());
        assertEquals("Idea con espacios", repository.findAll().get(0).getTitle());
        assertTrue(err().contains("comillas"));
        assertTrue(out().contains("¡Hasta luego!"));
    }

    @Test
    void tokenizeRespectsQuotes() {
        assertEquals(List.of("add", "mi idea larga", "-p", "alta"), TaskCli.tokenize("add \"mi idea larga\" -p alta"));
        assertEquals(List.of("add", ""), TaskCli.tokenize("add \"\""));
        assertThrows(InvalidTaskException.class, () -> TaskCli.tokenize("add \"abierta"));
    }
}
