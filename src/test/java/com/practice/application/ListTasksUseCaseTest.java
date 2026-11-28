package com.practice.application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.practice.application.ListTasksUseCase.Filter;
import com.practice.domain.model.Priority;
import com.practice.domain.model.Task;
import com.practice.support.Fixtures;
import com.practice.support.InMemoryTaskRepository;

class ListTasksUseCaseTest {

    private static final LocalDate TODAY = Fixtures.TODAY;

    private InMemoryTaskRepository repository;
    private ListTasksUseCase list;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTaskRepository();
        list = new ListTasksUseCase(repository, Fixtures.CLOCK);
        CreateTaskUseCase create = new CreateTaskUseCase(repository);
        create.create("Baja sin fecha", null, Priority.LOW, null);
        create.create("Alta para el viernes", null, Priority.HIGH, TODAY.plusDays(6));
        create.create("Alta para mañana", null, Priority.HIGH, TODAY.plusDays(1));
        create.create("Media vencida", null, Priority.MEDIUM, TODAY.minusDays(2));
        Task done = create.create("Alta hecha", null, Priority.HIGH, null);
        new UpdateTaskStatusUseCase(repository).complete(done.getId());
    }

    private static List<String> titles(List<Task> tasks) {
        return tasks.stream().map(Task::getTitle).toList();
    }

    @Test
    void pendingAreSortedByPriorityThenDueDate() {
        assertEquals(
                List.of("Alta para mañana", "Alta para el viernes", "Media vencida", "Baja sin fecha"),
                titles(list.list(Filter.PENDING)));
    }

    @Test
    void allPutsCompletedTasksLast() {
        List<String> all = titles(list.list(Filter.ALL));
        assertEquals(5, all.size());
        assertEquals("Alta hecha", all.get(all.size() - 1));
    }

    @Test
    void completedFilterShowsOnlyDoneTasks() {
        assertEquals(List.of("Alta hecha"), titles(list.list(Filter.COMPLETED)));
    }

    @Test
    void overdueUsesTheInjectedClock() {
        assertEquals(List.of("Media vencida"), titles(list.list(Filter.OVERDUE)));
    }

    @Test
    void emptyRepositoryGivesEmptyList() {
        ListTasksUseCase empty = new ListTasksUseCase(new InMemoryTaskRepository(), Fixtures.CLOCK);
        assertEquals(List.of(), empty.list(Filter.ALL));
    }
}
