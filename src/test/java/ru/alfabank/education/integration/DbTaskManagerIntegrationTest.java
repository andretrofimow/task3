package ru.alfabank.education.integration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.alfabank.education.config.PostgreSQLContainerInitializer;
import ru.alfabank.education.dto.CreateTaskRequestDto;
import ru.alfabank.education.dto.CreateTaskResponseDto;
import ru.alfabank.education.dto.TaskDto;
import ru.alfabank.education.dto.UpdateTaskRequestDto;
import ru.alfabank.education.exception.TaskNotFoundException;
import ru.alfabank.education.repository.TaskRepository;
import ru.alfabank.education.service.TaskService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class DbTaskManagerIntegrationTest implements PostgreSQLContainerInitializer {
    @Autowired
    private TaskRepository repository;
    @Autowired
    private TaskService taskService;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanBefore() {
        jdbcTemplate.execute("TRUNCATE TABLE task RESTART IDENTITY");
    }

    @AfterEach
    void cleanUp() {
        jdbcTemplate.execute("TRUNCATE TABLE task RESTART IDENTITY");
    }

    @Test
    void addTaskPersistsAndListTasksReturnsIt() {
        CreateTaskResponseDto response =
                taskService.createTask(new CreateTaskRequestDto("title", "OPEN").description("desc"));
        assertEquals("Создана новая задача", response.getMessage());

        List<TaskDto> tasks = taskService.getTasks();

        assertEquals(1, tasks.size());
        assertEquals("title", tasks.getFirst().getTitle());
        assertEquals("desc", tasks.getFirst().getDescription());
        assertEquals("OPEN", tasks.getFirst().getStatus());
    }

    @Test
    void updateTaskPersistsUpdatedValues() {
        taskService.createTask(new CreateTaskRequestDto("old", "OPEN").description("desc"));

        taskService.updateTask(1, new UpdateTaskRequestDto("new", "DONE").id(1).description("nd"));

        List<TaskDto> tasks = repository.findAll();
        assertEquals(1, tasks.size());
        assertEquals("new", tasks.getFirst().getTitle());
        assertEquals("nd", tasks.getFirst().getDescription());
        assertEquals("DONE", tasks.getFirst().getStatus());
    }

    @Test
    void deleteTaskRemovesRowFromDatabase() {
        taskService.createTask(new CreateTaskRequestDto("title1", "OPEN").description("description1"));
        taskService.createTask(new CreateTaskRequestDto("title2", "CLOSED").description("description2"));

        taskService.deleteTask(1);

        assertEquals(1, repository.findAll().size());
        assertEquals("title2", repository.findAll().getFirst().getTitle());
    }

    @Test
    void searchTaskReturnsMatchingRows() {
        taskService.createTask(new CreateTaskRequestDto("alpha", "OPEN").description("desc"));
        taskService.createTask(new CreateTaskRequestDto("plain", "OPEN").description("alpha"));

        List<TaskDto> results = taskService.searchTasks("alpha");

        assertEquals(2, results.size());
        assertTrue(results.stream()
                .anyMatch(task -> "alpha".equals(task.getTitle()) && "desc".equals(task.getDescription())));
        assertTrue(results.stream()
                .anyMatch(task -> "plain".equals(task.getTitle()) && "alpha".equals(task.getDescription())));
    }

    @Test
    void deleteTaskNotFoundThrowsAndLeavesDbUnchanged() {
        assertThrows(TaskNotFoundException.class, () -> taskService.deleteTask(999));

        assertTrue(repository.findAll().isEmpty());
    }
}
