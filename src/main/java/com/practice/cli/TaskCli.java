package com.practice.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import com.practice.application.ListTasksUseCase.Filter;
import com.practice.domain.exception.InvalidTaskException;
import com.practice.domain.exception.TaskNotFoundException;
import com.practice.domain.model.Priority;
import com.practice.domain.model.Task;
import com.practice.infrastructure.ServiceFactory;
import com.practice.infrastructure.persistence.PersistenceException;

/**
 * Adaptador de entrada: traduce comandos de consola a casos de uso y pinta el resultado.
 * No contiene reglas de negocio; solo lee argumentos, llama al caso de uso y formatea.
 */
public class TaskCli {

    static final int OK = 0;
    static final int USAGE_ERROR = 2;
    static final int NOT_FOUND = 3;
    static final int STORAGE_ERROR = 4;

    private static final String HELP = """
            Task Manager: ordena tus tareas e ideas.

            Uso: task <comando> [argumentos]   (sin comando: modo interactivo)

              add <título> [-d descripción] [-p alta|media|baja] [-f fecha]
                                            Anota una tarea. Fecha: hoy, mañana, +3, 2026-12-01
              list [--todas|--hechas|--vencidas]
                                            Lista las pendientes (por defecto), en orden de ataque
              show <id>                     Muestra el detalle de una tarea
              done <id>                     Marca una tarea como hecha
              undo <id>                     La vuelve a abrir
              prio <id> <alta|media|baja>   Cambia la prioridad
              due <id> <fecha|ninguna>      Pone o quita la fecha límite
              rename <id> <título>          Cambia el título
              rm <id>                       Borra una tarea
              help                          Muestra esta ayuda

            Ejemplo: task add "Preparar entrevista" -p alta -f +3
            """;

    private final ServiceFactory services;
    private final PrintStream out;
    private final PrintStream err;

    public TaskCli(ServiceFactory services, PrintStream out, PrintStream err) {
        this.services = services;
        this.out = out;
        this.err = err;
    }

    /** Ejecuta un comando y devuelve el código de salida (0 = bien). */
    public int run(String... args) {
        if (args.length == 0) {
            out.print(HELP);
            return OK;
        }
        String command = args[0].toLowerCase(Locale.ROOT);
        List<String> rest = Arrays.asList(args).subList(1, args.length);
        try {
            return switch (command) {
                case "add", "nueva" -> add(rest);
                case "list", "ls", "lista" -> list(rest);
                case "show", "ver" -> show(rest);
                case "done", "hecha" -> done(rest);
                case "undo", "reabrir" -> undo(rest);
                case "prio" -> prio(rest);
                case "due", "fecha" -> due(rest);
                case "rename", "renombrar" -> rename(rest);
                case "rm", "delete", "borrar" -> remove(rest);
                case "help", "ayuda", "-h", "--help" -> {
                    out.print(HELP);
                    yield OK;
                }
                default -> usage("Comando desconocido: '" + args[0] + "'. Escribe 'help' para ver los comandos.");
            };
        } catch (InvalidTaskException e) {
            return usage(e.getMessage());
        } catch (TaskNotFoundException e) {
            err.println("✗ " + e.getMessage());
            return NOT_FOUND;
        } catch (PersistenceException e) {
            err.println("✗ " + e.getMessage() + (e.getCause() != null ? ": " + e.getCause().getMessage() : ""));
            return STORAGE_ERROR;
        }
    }

    /** Modo interactivo: lee comandos línea a línea hasta "salir". */
    public void interactive(BufferedReader in) throws IOException {
        out.println("Task Manager · escribe 'help' para ver los comandos y 'salir' para terminar.");
        list(List.of());
        while (true) {
            out.print("\ntask> ");
            out.flush();
            String line = in.readLine();
            if (line == null) {
                return;
            }
            String trimmed = line.strip();
            if (trimmed.isEmpty()) {
                continue;
            }
            if (trimmed.equalsIgnoreCase("salir") || trimmed.equalsIgnoreCase("exit") || trimmed.equalsIgnoreCase("quit")) {
                out.println("¡Hasta luego!");
                return;
            }
            try {
                run(tokenize(trimmed).toArray(String[]::new));
            } catch (InvalidTaskException e) {
                usage(e.getMessage());
            }
        }
    }

    // ---------------------------------------------------------------- comandos

    private int add(List<String> args) {
        StringBuilder title = new StringBuilder();
        String description = null;
        Priority priority = Priority.MEDIUM;
        LocalDate due = null;
        for (int i = 0; i < args.size(); i++) {
            String a = args.get(i);
            switch (a) {
                case "-d", "--desc" -> description = value(args, ++i, a);
                case "-p", "--prio" -> priority = Priority.parse(value(args, ++i, a));
                case "-f", "--fecha", "--due" -> due = DateParser.parse(value(args, ++i, a), today());
                default -> title.append(title.length() == 0 ? "" : " ").append(a);
            }
        }
        Task task = services.createTask().create(title.toString(), description, priority, due);
        out.println("✓ Anotada #" + task.getId() + ": " + task.getTitle() + " (" + task.getPriority().label() + ")");
        return OK;
    }

    private int list(List<String> args) {
        Filter filter = Filter.PENDING;
        if (!args.isEmpty()) {
            filter = switch (args.get(0)) {
                case "--todas", "--all", "-a" -> Filter.ALL;
                case "--hechas", "--done" -> Filter.COMPLETED;
                case "--vencidas", "--overdue" -> Filter.OVERDUE;
                case "--pendientes", "--pending" -> Filter.PENDING;
                default -> throw new InvalidTaskException("Filtro desconocido: " + args.get(0));
            };
        }
        List<Task> tasks = services.listTasks().list(filter);
        if (tasks.isEmpty()) {
            out.println(filter == Filter.PENDING ? "Nada pendiente. Anota algo con: add \"mi idea\"" : "No hay tareas con ese filtro.");
            return OK;
        }
        LocalDate today = today();
        out.printf("%4s  %-5s  %-3s  %-44s  %s%n", "#", "PRIO", "", "TAREA", "FECHA");
        for (Task t : tasks) {
            out.printf("%4d  %-5s  %-3s  %-44s  %s%n",
                    t.getId(), t.getPriority().label(), t.isCompleted() ? "[x]" : "[ ]",
                    ellipsis(t.getTitle(), 44), dueText(t, today));
        }
        long pending = tasks.stream().filter(t -> !t.isCompleted()).count();
        out.println("\n" + tasks.size() + " tarea(s)" + (filter == Filter.ALL ? ", " + pending + " pendiente(s)" : ""));
        return OK;
    }

    private int show(List<String> args) {
        Task t = services.getTask().get(id(args));
        out.println("#" + t.getId() + "  " + t.getTitle());
        out.println("  Estado:     " + (t.isCompleted() ? "hecha" : "pendiente"));
        out.println("  Prioridad:  " + t.getPriority().label());
        out.println("  Fecha:      " + (t.getDueDate() == null ? "sin fecha" : dueText(t, today())));
        out.println("  Creada:     " + t.getCreatedAt().toLocalDate());
        if (t.getDescription() != null) {
            out.println("  Detalle:    " + t.getDescription());
        }
        return OK;
    }

    private int done(List<String> args) {
        Task t = services.updateStatus().complete(id(args));
        out.println("✓ Hecha #" + t.getId() + ": " + t.getTitle());
        return OK;
    }

    private int undo(List<String> args) {
        Task t = services.updateStatus().reopen(id(args));
        out.println("↺ Reabierta #" + t.getId() + ": " + t.getTitle());
        return OK;
    }

    private int prio(List<String> args) {
        long id = id(args);
        Priority p = Priority.parse(value(args, 1, "prioridad"));
        Task t = services.editTask().changePriority(id, p);
        out.println("✓ #" + t.getId() + " ahora tiene prioridad " + t.getPriority().label());
        return OK;
    }

    private int due(List<String> args) {
        long id = id(args);
        String raw = value(args, 1, "fecha");
        LocalDate date = raw.equalsIgnoreCase("ninguna") || raw.equalsIgnoreCase("none") ? null : DateParser.parse(raw, today());
        Task t = services.editTask().reschedule(id, date);
        out.println("✓ #" + t.getId() + (date == null ? " ya no tiene fecha límite" : " vence el " + date));
        return OK;
    }

    private int rename(List<String> args) {
        long id = id(args);
        String title = String.join(" ", args.subList(Math.min(1, args.size()), args.size()));
        Task t = services.editTask().rename(id, title);
        out.println("✓ #" + t.getId() + " ahora se llama: " + t.getTitle());
        return OK;
    }

    private int remove(List<String> args) {
        long id = id(args);
        services.deleteTask().delete(id);
        out.println("✓ Borrada #" + id);
        return OK;
    }

    // ---------------------------------------------------------------- utilidades

    private int usage(String message) {
        err.println("✗ " + message);
        return USAGE_ERROR;
    }

    private LocalDate today() {
        return LocalDate.now(services.clock());
    }

    private static long id(List<String> args) {
        String raw = value(args, 0, "id");
        try {
            return Long.parseLong(raw.replace("#", ""));
        } catch (NumberFormatException e) {
            throw new InvalidTaskException("El id debe ser un número, no '" + raw + "'");
        }
    }

    private static String value(List<String> args, int index, String name) {
        if (index >= args.size()) {
            throw new InvalidTaskException("Falta el valor de " + name);
        }
        return args.get(index);
    }

    static String dueText(Task t, LocalDate today) {
        if (t.getDueDate() == null) {
            return "";
        }
        long days = ChronoUnit.DAYS.between(today, t.getDueDate());
        String when;
        if (t.isCompleted()) {
            when = "";
        } else if (days < 0) {
            when = " · VENCIDA hace " + (-days) + (days == -1 ? " día" : " días");
        } else if (days == 0) {
            when = " · hoy";
        } else if (days == 1) {
            when = " · mañana";
        } else {
            when = " · en " + days + " días";
        }
        return t.getDueDate() + when;
    }

    private static String ellipsis(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 1) + "…";
    }

    /** Separa una línea en palabras respetando comillas: add "mi idea larga" -p alta. */
    static List<String> tokenize(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        boolean hasToken = false;
        for (char c : line.toCharArray()) {
            if (c == '"') {
                quoted = !quoted;
                hasToken = true;
            } else if (Character.isWhitespace(c) && !quoted) {
                if (hasToken) {
                    tokens.add(current.toString());
                    current.setLength(0);
                    hasToken = false;
                }
            } else {
                current.append(c);
                hasToken = true;
            }
        }
        if (quoted) {
            throw new InvalidTaskException("Falta cerrar unas comillas");
        }
        if (hasToken) {
            tokens.add(current.toString());
        }
        return tokens;
    }
}
