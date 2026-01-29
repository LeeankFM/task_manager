# Java Task Manager: Hexagonal Architecture & Design Patterns

A professional-grade Java application built to practice **SOLID principles**, **Clean Architecture**, and **Design Patterns** without external frameworks like Spring.

## Features

- **Hexagonal Architecture**: Complete separation between business logic and infrastructure.
- **JDBC Persistence**: Manual SQL management using SQLite.
- **Design Patterns**: 
    - **Singleton**: Centralized Database Configuration.
    - **Factory**: Automated Dependency Injection and Service assembly.
- **Automated Testing**: Unit tests with JUnit 5.
- **CI/CD**: GitHub Actions pipeline for automated builds and tests.

## Architecture Overview

The project follows the "Ports & Adapters" pattern:

- **Domain**: Pure business entities (`Task`) and repository interfaces.
- **Application**: Use cases (`Create`, `Get`, `Update`, `Delete`) that orchestrate domain logic.
- **Infrastructure**: Concrete implementations of repositories (`JdbcTaskRepository`), configuration (`DatabaseConfig`), and assembly (`ServiceFactory`).

## Technologies

- **Language**: Java 17
- **Database**: SQLite (JDBC)
- **Build Tool**: Maven
- **Testing**: JUnit 5
- **CI/CD**: GitHub Actions

## How to Run

1.  Clone the repository.
2.  Ensure you have Maven installed.
3.  Run the application:
    ```bash
    mvn compile exec:java -Dexec.mainClass="com.practice.Main"
    ```
4.  Run tests:
    ```bash
    mvn test
    ```

## Key Learnings

- Implementing **Manual Dependency Injection**.
- Mastering **JDBC lifecycle** (Connection, Statement, ResultSet).
- Applying the **Dependency Inversion Principle** to decouple logic from persistence.
- Ensuring thread-safety (theoretical) and global access with **Singleton**.
- Centralizing object instantiation with **Static Factories**.
