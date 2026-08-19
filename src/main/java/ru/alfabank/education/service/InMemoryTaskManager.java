package ru.alfabank.education.service;

import ru.alfabank.education.model.Task;

import java.util.ArrayList;
import java.util.List;

public class InMemoryTaskManager implements TaskManager {
    private final List<Task> tasks = new ArrayList<>();
    private int lastId;

    @Override
    public void addTask(String title, String description, String status) {
        tasks.add(new Task(lastId++, title, description, status));
        System.out.println("Задача добавлена.");
    }

    @Override
    public void deleteTask(int index) {
        if (isInvalidIndex(index)) {
            System.out.println("Ошибка удаления. Задачи с таким номером не существует.");
            return;
        }
        tasks.remove(index);
        System.out.println("Задача удалена.");
    }

    private boolean isInvalidIndex(int taskIndex) {
        return taskIndex < 1 || taskIndex > tasks.size();
    }

    @Override
    public void searchTask(String query) {
        boolean found = false;
        for (int taskIndex = 0; taskIndex < tasks.size(); taskIndex++) {
            Task task = tasks.get(taskIndex);
            if (task.title().contains(query)
                    || task.description().contains(query)) {
                printTask(taskIndex);
                found = true;
            }
        }
        if (!found) {
            System.out.println("Задачи, соответствующие запросу, не найдены.");
        }
    }

    private void printTask(int taskIndex) {
        System.out.println(taskIndex + 1 + ". " + tasks.get(taskIndex));
    }

    @Override
    public void updateTask(int index, String title, String description, String status) {
        if (isInvalidIndex(index)) {
            System.out.println("Ошибка обнвления. Задачи с таким номером не существует.");
            return;
        }
        tasks.set(index - 1, new Task(index, title, description, status));
        System.out.println("Задача обновлена.");
    }

    @Override
    public void listTasks() {
        if (tasks.isEmpty()) {
            System.out.println("Список задач пуст.");
            return;
        }
        System.out.println("Текущий список задач:");
        for (int taskIndex = 0; taskIndex < tasks.size(); taskIndex++) {
            printTask(taskIndex);
        }
    }
}
