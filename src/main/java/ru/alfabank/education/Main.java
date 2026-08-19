package ru.alfabank.education;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import ru.alfabank.education.service.TaskManager;

import java.util.Scanner;

@SpringBootApplication
public class Main {
    private static final int INVALID_INDEX = -1;

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(Main.class, args);
        TaskManager taskManager = (TaskManager) context.getBean("dbTaskManager");

        Scanner scanner = new Scanner(System.in);
        String title;
        String description;
        String status;

        System.out.println("Программа управления задачами.");
        System.out.println("Доступные команды: add, delete, search, update, list, exit");
        while (true) {
            System.out.print("Введите команду:");
            String command = scanner.nextLine().trim().toLowerCase();

            switch (command) {
                case "add":
                    System.out.print("Введите заголовок задачи: ");
                    title = scanner.nextLine();

                    System.out.print("Введите описание задачи: ");
                    description = scanner.nextLine();

                    System.out.print("Введите статус задачи: ");
                    status = scanner.nextLine();

                    taskManager.addTask(title, description, status);
                    break;
                case "delete":
                    System.out.print("Введите номер задачи для удаления: ");
                    taskManager.deleteTask(parseTaskIndex(scanner.nextLine()));
                    break;
                case "search":
                    System.out.print("Введите текст для поиска: ");
                    taskManager.searchTask(scanner.nextLine());
                    break;
                case "update":
                    System.out.print("Введите индекс редактируемой задачи: ");
                    String updateIndex = scanner.nextLine();

                    System.out.print("Введите новый заголовок задачи: ");
                    title = scanner.nextLine();

                    System.out.print("Введите новое описание задачи: ");
                    description = scanner.nextLine();

                    System.out.print("Введите новый статус задачи: ");
                    status = scanner.nextLine();

                    taskManager.updateTask(parseTaskIndex(updateIndex), title, description, status);
                    break;
                case "list":
                    taskManager.listTasks();
                    break;
                case "exit":
                    System.out.println("Завершение работы.");
                    scanner.close();
                    return;
                default:
                    System.out.println("Неизвестная команда. Доступные: add, delete, search, update, list, exit");
            }
        }
    }

    private static int parseTaskIndex(String inputValue) {
        try {
            return Integer.parseInt(inputValue.trim());
        } catch (NumberFormatException e) {
            System.out.println("Некорректный номер задачи.");
            return INVALID_INDEX;
        }
    }
}