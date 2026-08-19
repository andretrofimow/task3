package ru.alfabank.education.service;

public interface TaskManager {
    void addTask(String title, String description, String status);

    void deleteTask(int index);

    void searchTask(String query);

    void updateTask(int index, String title, String description, String status);

    void listTasks();
}
