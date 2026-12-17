package ru.alfabank.education.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.alfabank.education.dto.CreateTaskRequestDto;
import ru.alfabank.education.dto.CreateTaskResponseDto;
import ru.alfabank.education.dto.DeleteTaskResponseDto;
import ru.alfabank.education.dto.TaskDto;
import ru.alfabank.education.dto.UpdateTaskRequestDto;
import ru.alfabank.education.dto.UpdateTaskResponseDto;
import ru.alfabank.education.service.TaskService;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public List<TaskDto> getTasks() {
        return taskService.getTasks();
    }

    @GetMapping("/search")
    public List<TaskDto> searchTasks(@RequestParam("query") String query) {
        return taskService.searchTasks(query);
    }

    @GetMapping("/{id}")
    public TaskDto getTask(@PathVariable("id") int id) {
        return taskService.getTask(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreateTaskResponseDto createTask(@RequestBody CreateTaskRequestDto createTaskDto) {
        return taskService.createTask(createTaskDto);
    }

    @PutMapping("/{id}")
    public UpdateTaskResponseDto updateTask(@PathVariable("id") int id,
                                            @RequestBody UpdateTaskRequestDto updateTaskDto) {
        return taskService.updateTask(id, updateTaskDto);
    }

    @DeleteMapping("/{id}")
    public DeleteTaskResponseDto deleteTask(@PathVariable("id") int id) {
        return taskService.deleteTask(id);
    }
}