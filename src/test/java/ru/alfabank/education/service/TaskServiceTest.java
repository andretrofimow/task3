package ru.alfabank.education.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.alfabank.education.dto.CreateTaskRequestDto;
import ru.alfabank.education.dto.CreateTaskResponseDto;
import ru.alfabank.education.dto.DeleteTaskResponseDto;
import ru.alfabank.education.dto.TaskDto;
import ru.alfabank.education.dto.UpdateTaskRequestDto;
import ru.alfabank.education.dto.UpdateTaskResponseDto;
import ru.alfabank.education.exception.TaskNotFoundException;
import ru.alfabank.education.repository.TaskRepository;

import java.util.List;
import java.util.Optional;

import static java.util.Collections.emptyList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {
    private final TaskRepository taskRepository = mock(TaskRepository.class);
    private final TaskService taskService = new TaskService(taskRepository);

    @Test
    void createTaskSavesAndReturnsResponse() {
        var createTaskDto = new CreateTaskRequestDto("title", "status").description("description");

        var response = taskService.createTask(createTaskDto);

        assertEquals(new CreateTaskResponseDto("Создана новая задача"), response);
        verify(taskRepository).save(eq(createTaskDto));
    }

    @Test
    void deleteTaskSuccessTest() {
        when(taskRepository.deleteById(5)).thenReturn(1);

        var response = taskService.deleteTask(5);

        assertEquals(new DeleteTaskResponseDto("Задача удалена"), response);
        verify(taskRepository).deleteById(5);
    }

    @Test
    void deleteTaskThrowsExceptionIfTaskNotFound() {
        when(taskRepository.deleteById(5)).thenReturn(0);

        var ex = assertThrows(TaskNotFoundException.class, () ->
                taskService.deleteTask(5));

        assertEquals("Задача с id 5 не найдена", ex.getMessage());
        verify(taskRepository).deleteById(5);
    }

    @Test
    void searchTaskSuccessTest() {
        var task = new TaskDto(1, "title", "status").description("description");
        when(taskRepository.searchByTitleOrDescription("foo")).thenReturn(List.of(task));

        var result = taskService.searchTasks("foo");

        assertEquals(List.of(task), result);
        verify(taskRepository).searchByTitleOrDescription("foo");
    }

    @Test
    void searchTaskReturnsNothingWhenNoMatches() {
        when(taskRepository.searchByTitleOrDescription("foo")).thenReturn(List.of());

        assertEquals(emptyList(), taskService.searchTasks("foo"));

        verify(taskRepository).searchByTitleOrDescription("foo");
    }

    @Test
    void updateTaskSuccessTest() {
        var updateTaskDto = new UpdateTaskRequestDto("title", "status").id(7).description("description");
        when(taskRepository.update(7, updateTaskDto)).thenReturn(1);

        var response = taskService.updateTask(7, updateTaskDto);

        assertEquals(new UpdateTaskResponseDto("Задача обновлена"), response);
        verify(taskRepository).update(eq(7), eq(updateTaskDto));
    }

    @Test
    void updateTaskThrowsExceptionIfTaskNotFound() {
        var updateTaskDto = new UpdateTaskRequestDto("title", "status").id(7).description("description");
        when(taskRepository.update(7, updateTaskDto)).thenReturn(0);

        var ex = assertThrows(TaskNotFoundException.class, () ->
                taskService.updateTask(7, updateTaskDto));

        assertEquals("Задача с id 7 не найдена", ex.getMessage());
        verify(taskRepository).update(eq(7), eq(updateTaskDto));
    }

    @Test
    void getTasksSuccessTest() {
        var task = new TaskDto(1, "title", "status").description("description");
        when(taskRepository.findAll()).thenReturn(List.of(task));

        var result = taskService.getTasks();

        assertEquals(List.of(task), result);
        verify(taskRepository).findAll();
    }

    @Test
    void getTaskReturnsTaskWhenFound() {
        var task = new TaskDto(3, "title", "OPEN").description("description");
        when(taskRepository.findById(3)).thenReturn(Optional.of(task));

        assertEquals(task, taskService.getTask(3));
        verify(taskRepository).findById(3);
    }

    @Test
    void getTaskThrowsExceptionWhenNotFound() {
        when(taskRepository.findById(42)).thenReturn(Optional.empty());

        var ex = assertThrows(TaskNotFoundException.class, () ->
                taskService.getTask(42));

        assertEquals("Задача с id 42 не найдена", ex.getMessage());
        verify(taskRepository).findById(42);
    }

    @Test
    void getTasksReturnsEmptyListWhenNoTasks() {
        when(taskRepository.findAll()).thenReturn(emptyList());

        assertTrue(taskService.getTasks().isEmpty());
    }
}
