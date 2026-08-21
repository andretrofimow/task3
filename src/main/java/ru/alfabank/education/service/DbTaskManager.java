package ru.alfabank.education.service;

import org.springframework.stereotype.Component;
import ru.alfabank.education.dto.CreateTaskDTO;
import ru.alfabank.education.dto.TaskDTO;
import ru.alfabank.education.dto.UpdateTaskDTO;
import ru.alfabank.education.repository.TaskRepository;

import java.util.List;

@Component
public class DbTaskManager implements TaskManager {
    private final TaskRepository taskRepository;

    public DbTaskManager(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public void addTask(String title, String description, String status) {
        taskRepository.save(new CreateTaskDTO(title, description, status));
    }

    @Override
    public void deleteTask(int id) {
        int deletedById = taskRepository.deleteById(id);
        if (deletedById == 0) {
            System.out.println("Задача с id " + id + " не найдена для удаления");
        } else {
            System.out.println("Задача удалена.");
        }
    }

    @Override
    public void searchTask(String query) {
        List<TaskDTO> tasks = taskRepository.searchByTitleOrDescription(query);
        for (TaskDTO task : tasks) {
            System.out.println(task);
        }
    }

    @Override
    public void updateTask(int id, String title, String description, String status) {
        int updated = taskRepository.update(new UpdateTaskDTO(id, title, description, status));
        if (updated == 0) {
            System.out.println("Задача с id " + id + " не найдена для обновления");
        } else {
            System.out.println("Задача обновлена.");
        }
    }

    @Override
    public void listTasks() {
        List<TaskDTO> tasks = taskRepository.findAll();
        for (TaskDTO task : tasks) {
            System.out.println(task);
        }
    }
}
