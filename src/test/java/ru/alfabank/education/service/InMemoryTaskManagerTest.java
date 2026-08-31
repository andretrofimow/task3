package ru.alfabank.education.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.alfabank.education.model.Task;

import java.io.PrintStream;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class InMemoryTaskManagerTest {
    private final PrintStream printStream = mock(PrintStream.class);
    private final InMemoryTaskManager inMemoryTaskManager = new InMemoryTaskManager();

    @BeforeEach
    void setUp() {
        System.setOut(printStream);
    }

    @Test
    void addTaskAddsNewTaskAndPrintsSuccessMessage() {
        inMemoryTaskManager.addTask("title", "description", "OPEN");
        verify(printStream).println("Задача добавлена.");

        inMemoryTaskManager.listTasks();
        verify(printStream).println("Текущий список задач:");
        verify(printStream).println("1. " + new Task(0, "title", "description", "OPEN"));
    }

    @Test
    void deleteTaskRemovesTaskAndPrintsSuccess() {
        inMemoryTaskManager.addTask("title1", "description1", "OPEN");
        inMemoryTaskManager.addTask("title2", "description2", "CLOSED");

        inMemoryTaskManager.deleteTask(1);

        inMemoryTaskManager.listTasks();

        verify(printStream).println("Текущий список задач:");
        verify(printStream).println("1. " + new Task(0, "title1", "description1", "OPEN"));
    }

    @Test
    void deleteTaskWithInvalidIndexPrintsError() {
        inMemoryTaskManager.deleteTask(5);

        verify(printStream).println("Ошибка удаления. Задачи с таким номером не существует.");
    }

    @Test
    void searchTaskPrintsMatchingAndSkipsNonMatching() {
        inMemoryTaskManager.addTask("alpha", "desc", "OPEN");
        inMemoryTaskManager.addTask("beta", "alpha", "OPEN");
        inMemoryTaskManager.addTask("gamma", "desc", "OPEN");

        inMemoryTaskManager.searchTask("alpha");

        verify(printStream).println("1. " + new Task(0, "alpha", "desc", "OPEN"));
        verify(printStream).println("2. " + new Task(1, "beta", "alpha", "OPEN"));
    }

    @Test
    void searchTaskPrintsNotFoundWhenNoMatches() {
        inMemoryTaskManager.addTask("alpha", "description", "OPEN");

        inMemoryTaskManager.searchTask("zzz");

        verify(printStream).println("Задачи, соответствующие запросу, не найдены.");
    }

    @Test
    void updateTaskReplacesTaskAndPrintsSuccess() {
        inMemoryTaskManager.addTask("oldTitle", "oldDescription", "OPEN");

        inMemoryTaskManager.updateTask(1, "newTitle", "newDescription", "DONE");

        inMemoryTaskManager.listTasks();
        verify(printStream).println("Текущий список задач:");
        verify(printStream).println("1. " + new Task(1, "newTitle", "newDescription", "DONE"));
    }

    @Test
    void updateTaskWithInvalidIndexPrintsError() {
        inMemoryTaskManager.updateTask(3, "unknownTitle", "unknownDescription", "DONE");

        verify(printStream).println("Ошибка обнвления. Задачи с таким номером не существует.");
    }

    @Test
    void listTasksPrintsEmptyMessageWhenNoTasks() {
        inMemoryTaskManager.listTasks();

        verify(printStream).println("Список задач пуст.");
    }

    @Test
    void listTasksPrintsHeaderAndAllTasks() {
        inMemoryTaskManager.addTask("title1", "description1", "OPEN");
        inMemoryTaskManager.addTask("title2", "description2", "CLOSED");

        inMemoryTaskManager.listTasks();

        verify(printStream).println("Текущий список задач:");
        verify(printStream).println("1. " + new Task(0, "title1", "description1", "OPEN"));
        verify(printStream).println("2. " + new Task(1, "title2", "description2", "CLOSED"));
    }
}