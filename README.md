# Task Manager

**Un gestor de tareas por consola para ordenar ideas y pendientes**, hecho en Java 17 puro (sin Spring)
para practicar **arquitectura hexagonal, SOLID, patrones de diseño y JDBC**.

[![CI](https://github.com/LeeankFM/task_manager/actions/workflows/maven.yml/badge.svg)](https://github.com/LeeankFM/task_manager/actions/workflows/maven.yml)
![Java](https://img.shields.io/badge/Java-17%20%7C%2021-ED8B00?logo=openjdk&logoColor=white)
![Tests](https://img.shields.io/badge/tests-78-2ea44f)
![Cobertura](https://img.shields.io/badge/cobertura-94%25-2ea44f)
![SQLite](https://img.shields.io/badge/SQLite-JDBC-003B57?logo=sqlite&logoColor=white)

```text
$ task add "Preparar entrevista" -p alta -f +3 -d "Repasar SOLID y CI/CD"
✓ Anotada #1: Preparar entrevista (alta)

$ task list
   #  PRIO        TAREA                                         FECHA
   1  alta   [ ]  Preparar entrevista                           2026-12-01 · en 3 días
   3  media  [ ]  Pagar el dominio                              2026-11-25 · VENCIDA hace 3 días
   2  baja   [ ]  Idea: app de hábitos

3 tarea(s)

$ task done 1
✓ Hecha #1: Preparar entrevista
```

## Por qué existe

Nació para poner orden entre muchas ideas sueltas. Era también una excusa para practicar diseño de software
sin que un framework lo hiciera por mí: cada capa, cada dependencia y cada consulta SQL están escritas a mano.

## Qué puede hacer

| Comando | Qué hace |
|---|---|
| `add <título> [-d detalle] [-p alta\|media\|baja] [-f fecha]` | Anota una tarea. Fechas: `hoy`, `mañana`, `+3`, `2026-12-01`, `01/12/2026` |
| `list [--todas\|--hechas\|--vencidas]` | Pendientes en orden de ataque: prioridad, fecha límite y antigüedad |
| `show <id>` | Detalle de una tarea |
| `done <id>` / `undo <id>` | Marcar como hecha / volver a abrir |
| `prio <id> <prioridad>` · `due <id> <fecha\|ninguna>` · `rename <id> <título>` | Editar |
| `rm <id>` | Borrar |
| *(sin argumentos)* | Modo interactivo, con prompt `task>` |

Las tareas se guardan en `~/.task-manager/tasks.db`. Se puede cambiar con la variable `TASKS_DB` o con `-Dtasks.db=...`.

## Arquitectura

Hexagonal (puertos y adaptadores). **El dominio no conoce ni la consola ni SQLite.**

```mermaid
flowchart LR
  CLI["cli/TaskCli<br/>adaptador de entrada"] --> UC["application/<br/>casos de uso"]
  UC --> D["domain/<br/>Task · Priority · excepciones"]
  UC --> P(["TaskRepository<br/>puerto"])
  J["infrastructure/<br/>JdbcTaskRepository (SQLite)"] -. implementa .-> P
  M["tests/<br/>InMemoryTaskRepository"] -. implementa .-> P
  F["ServiceFactory<br/>raíz de composición"] --> UC
  F --> J
```

```text
src/main/java/com/practice
├── domain        Task (reglas: título obligatorio, complete/reopen, isOverdue), Priority,
│                 TaskRepository (puerto), InvalidTaskException, TaskNotFoundException
├── application   CreateTask, GetTask, ListTasks, UpdateTaskStatus, EditTask, DeleteTask
├── infrastructure
│   ├── persistence  JdbcTaskRepository, DatabaseConfig, PersistenceException
│   └── ServiceFactory
├── cli           TaskCli (comandos y modo interactivo), DateParser
└── Main
```

### Decisiones de diseño

- **Inversión de dependencias (la D de SOLID).** Los casos de uso dependen de la interfaz `TaskRepository`, no de JDBC. En los tests se cambia por `InMemoryTaskRepository` sin tocar una línea de lógica.
- **Un caso de uso por intención** (responsabilidad única). La consola solo traduce comandos; no decide nada.
- **Dominio que se protege solo.** `Task` no tiene setters públicos: el estado cambia con `complete()`, `reopen()` o `rename()`, que validan las reglas. El id solo se asigna una vez.
- **Errores con significado.** Hay excepciones de dominio (`TaskNotFoundException`, `InvalidTaskException`) y de infraestructura (`PersistenceException`). La consola las convierte en mensajes claros y en códigos de salida (2 uso, 3 no encontrada, 4 almacenamiento).
- **Reloj inyectado** (`Clock`). "Vencida", "hoy" y "mañana" se prueban con una fecha fija.

### Patrones

| Patrón | Dónde | Para qué |
|---|---|---|
| **Singleton** | `DatabaseConfig` | Una sola configuración. Usa el *holder idiom*: perezoso y seguro entre hilos sin `synchronized` |
| **Factory / composition root** | `ServiceFactory` | El único sitio que conoce las clases concretas; monta los casos de uso |
| **Repository** | `TaskRepository` + `JdbcTaskRepository` | Aísla el almacenamiento del dominio |
| **Adapter** | `TaskCli`, `JdbcTaskRepository` | Entrada (consola) y salida (SQLite) de la arquitectura hexagonal |

### Persistencia con JDBC

- SQL escrito a mano y siempre con `PreparedStatement`, sin concatenar valores.
- `try-with-resources` en todas las conexiones.
- **Migración automática.** Si encuentra una base de la versión 1 (sin prioridad ni fechas), añade las columnas con `ALTER TABLE` sin perder tareas. Hay un test que lo comprueba.

## Calidad

- **78 tests con JUnit 5**: dominio, casos de uso con repositorio en memoria, integración con un SQLite real en una carpeta temporal y la consola completa (incluido el modo interactivo).
- **Cobertura con JaCoCo: 94 % de líneas.** `mvn verify` falla si baja del 80 %.
- **GitHub Actions** en Java 17 y 21:
  - Compila, prueba y comprueba la cobertura.
  - Ejecuta el jar con una tarea de prueba.
  - Guarda el informe de cobertura y el jar como artefactos.

## Ejecutar

Requisitos: Java 17+ y Maven.

```bash
mvn verify                              # tests + cobertura + jar
java -jar target/task-manager.jar list  # usar la app
java -jar target/task-manager.jar       # modo interactivo
```

Informe de cobertura: `target/site/jacoco/index.html`.

**Atajo (opcional).** Para escribir solo `task`:
- **PowerShell:** `function task { java -jar C:\ruta\task-manager.jar @args }` en tu `$PROFILE`.
- **bash/zsh:** `alias task='java -jar ~/ruta/task-manager.jar'`.
