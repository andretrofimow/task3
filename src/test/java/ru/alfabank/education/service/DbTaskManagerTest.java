package ru.alfabank.education.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.alfabank.education.dto.CreateTaskDTO;
import ru.alfabank.education.dto.TaskDTO;
import ru.alfabank.education.dto.UpdateTaskDTO;
import ru.alfabank.education.repository.TaskRepository;

import java.io.PrintStream;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DbTaskManagerTest {
    private final TaskRepository taskRepository = mock(TaskRepository.class);
    private final DbTaskManager manager = new DbTaskManager(taskRepository);;
    private final PrintStream printStream = mock(PrintStream.class);

    @BeforeEach
    void setUp() {
        System.setOut(printStream);
    }

    @Test
    void addTaskSavesCreateTaskDtoWithGivenValues() {
        manager.addTask("title", "description", "status");

        verify(taskRepository).save(eq(new CreateTaskDTO("title", "description", "status")));
        verifyNoInteractions(printStream);
    }

    @Test
    void deleteTaskPrintsSuccessMessageWhenDeleted() {
        when(taskRepository.deleteById(5)).thenReturn(1);

        manager.deleteTask(5);

        verify(taskRepository).deleteById(5);
        verify(printStream).println("Задача удалена.");
    }

    @Test
    void deleteTaskPrintsNotFoundWhenNothingDeleted() {
        when(taskRepository.deleteById(5)).thenReturn(0);

        manager.deleteTask(5);

        verify(taskRepository).deleteById(5);
        verify(printStream).println("Задача с id 5 не найдена для удаления");
    }

    @Test
    void searchTaskPrintsAllFoundTasks() {
        TaskDTO task = new TaskDTO(1, "title", "description", "status");
        when(taskRepository.searchByTitleOrDescription("foo")).thenReturn(List.of(task));

        manager.searchTask("foo");

        verify(taskRepository).searchByTitleOrDescription("foo");
        verify(printStream).println(task);
    }

    @Test
    void searchTaskPrintsNothingWhenNoMatches() {
        when(taskRepository.searchByTitleOrDescription("foo")).thenReturn(List.of());

        manager.searchTask("foo");

        verify(taskRepository).searchByTitleOrDescription("foo");
        verifyNoInteractions(printStream);
    }

    @Test
    void updateTaskPrintsSuccessMessageWhenUpdated() {
        when(taskRepository.update(any(UpdateTaskDTO.class))).thenReturn(1);

        manager.updateTask(7, "title", "description", "status");

        verify(taskRepository).update(eq(new UpdateTaskDTO(7, "title", "description", "status")));
        verify(printStream).println("Задача обновлена.");
    }

    @Test
    void updateTaskPrintsNotFoundWhenNothingUpdated() {
        when(taskRepository.update(any(UpdateTaskDTO.class))).thenReturn(0);

        manager.updateTask(7, "title", "description", "status");

        verify(taskRepository).update(eq(new UpdateTaskDTO(7, "title", "description", "status")));
        verify(printStream).println("Задача с id 7 не найдена для обновления");
    }

    @Test
    void listTasksPrintsAllTasks() {
        TaskDTO task = new TaskDTO(1, "title", "description", "status");
        when(taskRepository.findAll()).thenReturn(List.of(task));

        manager.listTasks();

        verify(taskRepository).findAll();
        verify(printStream).println(task);
    }
}