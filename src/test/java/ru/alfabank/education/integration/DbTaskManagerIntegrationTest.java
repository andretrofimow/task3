package ru.alfabank.education.integration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import ru.alfabank.education.config.PostgreSQLContainerInitializer;
import ru.alfabank.education.dto.TaskDTO;
import ru.alfabank.education.repository.TaskRepository;
import ru.alfabank.education.service.DbTaskManager;

import java.io.PrintStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

@SpringBootTest
@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
class DbTaskManagerIntegrationTest implements PostgreSQLContainerInitializer {
    @Mock
    private PrintStream printStream;
    @Autowired
    private TaskRepository repository;
    @Autowired
    private DbTaskManager manager;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        System.setOut(printStream);
    }

    @AfterEach
    void cleanUp() {
        jdbcTemplate.execute("TRUNCATE TABLE task RESTART IDENTITY");
    }

    @Test
    void addTaskPersistsAndListTasksReturnsIt() {
        manager.addTask("title", "desc", "OPEN");

        manager.listTasks();

        List<TaskDTO> tasks = repository.findAll();
        assertEquals(1, tasks.size());
        verify(printStream).println(tasks.getFirst());
    }

    @Test
    void updateTaskPersistsUpdatedValues() {
        manager.addTask("old", "desc", "OPEN");

        manager.updateTask(1, "new", "nd", "DONE");

        List<TaskDTO> tasks = repository.findAll();
        assertEquals(1, tasks.size());
        assertEquals("new", tasks.getFirst().title());
        assertEquals("nd", tasks.getFirst().description());
        assertEquals("DONE", tasks.getFirst().status());
    }

    @Test
    void deleteTaskRemovesRowFromDatabase() {
        manager.addTask("title1", "description1", "OPEN");
        manager.addTask("title2", "description2", "CLOSED");

        manager.deleteTask(1);

        assertEquals(1, repository.findAll().size());
        assertEquals("title2", repository.findAll().getFirst().title());
    }

    @Test
    void searchTaskReturnsMatchingRows() {
        manager.addTask("alpha", "desc", "OPEN");
        manager.addTask("plain", "alpha", "OPEN");

        manager.searchTask("alpha");

        List<TaskDTO> results = repository.findAll();
        assertEquals(2, results.size());
        verify(printStream).println(results.get(0));
        verify(printStream).println(results.get(1));
    }

    @Test
    void deleteTaskNotFoundPrintsNothingToDb() {
        manager.deleteTask(999);

        verify(printStream).println("Задача с id 999 не найдена для удаления");
    }
}