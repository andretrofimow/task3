package ru.alfabank.education.service;

import org.springframework.stereotype.Service;
import ru.alfabank.education.dto.CreateTaskRequestDto;
import ru.alfabank.education.dto.CreateTaskResponseDto;
import ru.alfabank.education.dto.DeleteTaskResponseDto;
import ru.alfabank.education.dto.TaskDto;
import ru.alfabank.education.dto.UpdateTaskRequestDto;
import ru.alfabank.education.dto.UpdateTaskResponseDto;
import ru.alfabank.education.exception.TaskNotFoundException;
import ru.alfabank.education.repository.TaskRepository;

import java.util.List;

@Service
public class TaskService {
    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<TaskDto> getTasks() {
        return taskRepository.findAll();
    }

    public List<TaskDto> searchTasks(String query) {
        return taskRepository.searchByTitleOrDescription(query);
    }

    public TaskDto getTask(int id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    public CreateTaskResponseDto createTask(CreateTaskRequestDto createTaskDto) {
        taskRepository.save(createTaskDto);
        return new CreateTaskResponseDto("Создана новая задача");
    }

    public UpdateTaskResponseDto updateTask(int id, UpdateTaskRequestDto updateTaskDto) {
        int updated = taskRepository.update(id, updateTaskDto);
        if (updated == 0) {
            throw new TaskNotFoundException(id);
        }
        return new UpdateTaskResponseDto("Задача обновлена");
    }

    public DeleteTaskResponseDto deleteTask(int id) {
        int deleted = taskRepository.deleteById(id);
        if (deleted == 0) {
            throw new TaskNotFoundException(id);
        }
        return new DeleteTaskResponseDto("Задача удалена");
    }
}
