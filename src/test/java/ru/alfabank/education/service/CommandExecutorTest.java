package ru.alfabank.education.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.PrintStream;

import static java.lang.String.join;
import static java.lang.System.lineSeparator;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class CommandExecutorTest {
    private final PrintStream printStream = mock(PrintStream.class);
    private final TaskManager taskManager = mock(TaskManager.class);
    private final CommandExecutor executor = new CommandExecutor(taskManager);;

    @BeforeEach
    void setUp() {
        System.setOut(printStream);
    }

    @Test
    void executesAddCommandAndPassesValuesToTaskManager() {
        sendCommands(
                "add",
                "Title",
                "Desc",
                "OPEN",
                "exit"
        );

        executor.run();

        verify(taskManager).addTask("Title", "Desc", "OPEN");
    }

    @Test
    void executesDeleteCommandWithParsedIndex() {
        sendCommands(
                "delete",
                "3",
                "exit"
        );

        executor.run();

        verify(taskManager).deleteTask(3);
    }

    @Test
    void executesDeleteWithInvalidIndexPassingMinusOne() {
        sendCommands(
                "delete",
                "not-a-number",
                "exit"
        );

        executor.run();

        verify(taskManager).deleteTask(-1);
        verify(printStream).println("Некорректный номер задачи.");
    }

    @Test
    void executesSearchCommandPassingQuery() {
        sendCommands(
                "search",
                "query",
                "exit"
        );

        executor.run();

        verify(taskManager).searchTask("query");
    }

    @Test
    void executesUpdateCommandPassingValuesToTaskManager() {
        sendCommands(
                "update",
                "7",
                "new",
                "nd",
                "DONE",
                "exit"
        );

        executor.run();

        verify(taskManager).updateTask(7, "new", "nd", "DONE");
    }

    @Test
    void executesListCommand() {
        sendCommands(
                "list",
                "exit"
        );

        executor.run();

        verify(taskManager).listTasks();
    }

    @Test
    void commandIsTrimmedAndLowercased() {
        sendCommands(
                "  ADD  ",
                "Title",
                "Desc",
                "OPEN",
                "exit"
        );

        executor.run();

        verify(taskManager).addTask("Title", "Desc", "OPEN");
    }

    @Test
    void unknownCommandPrintsMessage() {
        sendCommands(
                "unknownCommand",
                "exit"
        );

        executor.run();

        verify(printStream).println("Неизвестная команда. Доступные: add, delete, search, update, list, exit");
    }

    private void sendCommands(String... lines) {
        String input = join(lineSeparator(), lines) + lineSeparator();
        System.setIn(new ByteArrayInputStream(input.getBytes(UTF_8)));
    }
}