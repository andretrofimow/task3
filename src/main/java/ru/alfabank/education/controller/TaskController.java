package ru.alfabank.education.controller;

import org.springframework.web.bind.annotation.RestController;
import ru.alfabank.education.api.TasksApi;
import ru.alfabank.education.dto.CreateTaskRequestDto;
import ru.alfabank.education.dto.CreateTaskResponseDto;
import ru.alfabank.education.dto.DeleteTaskResponseDto;
import ru.alfabank.education.dto.TaskDto;
import ru.alfabank.education.dto.UpdateTaskRequestDto;
import ru.alfabank.education.dto.UpdateTaskResponseDto;
import ru.alfabank.education.service.TaskService;

import java.util.List;

@RestController
public class TaskController implements TasksApi {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @Override
    public List<TaskDto> getTasks() {
        return taskService.getTasks();
    }

    @Override
    public List<TaskDto> searchTasks(String query) {
        return taskService.searchTasks(query);
    }

    @Override
    public TaskDto getTask(Integer id) {
        return taskService.getTask(id);
    }

    @Override
    public CreateTaskResponseDto createTask(CreateTaskRequestDto createTaskRequestDto) {
        return taskService.createTask(createTaskRequestDto);
    }

    @Override
    public UpdateTaskResponseDto updateTask(Integer id, UpdateTaskRequestDto updateTaskRequestDto) {
        return taskService.updateTask(id, updateTaskRequestDto);
    }

    @Override
    public DeleteTaskResponseDto deleteTask(Integer id) {
        return taskService.deleteTask(id);
    }
}
