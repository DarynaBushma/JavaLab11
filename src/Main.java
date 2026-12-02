import dao.CompanyDao;
import db.DatabaseConnection;
import model.Employee;
import model.TaskItem;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try {
            DatabaseConnection dbConnection = new DatabaseConnection();
            CompanyDao dao = new CompanyDao(dbConnection);
            dao.initializeDatabase();
            System.out.println("Успішно встановлено з'єднання з базою даних.");

            Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
            boolean running = true;

            while (running) {
                printMenu();
                if (!scanner.hasNextLine()) {
                    break;
                }
                String choice = scanner.nextLine().trim();

                switch (choice) {
                    case "1" -> {
                        System.out.println("\n=== Список усіх співробітників ===");
                        printEmployees(dao.getAllEmployees());
                    }
                    case "2" -> {
                        System.out.println("\n=== Список усіх завдань ===");
                        printTasks(dao.getAllTasks());
                    }
                    case "3" -> {
                        System.out.print("Введіть номер відділу (1-3): ");
                        int deptId = Integer.parseInt(scanner.nextLine().trim());
                        System.out.println("\n=== Співробітники відділу #" + deptId + " ===");
                        printEmployees(dao.getEmployeesByDepartment(deptId));
                    }
                    case "4" -> {
                        System.out.print("Введіть ID співробітника: ");
                        int empId = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Введіть опис нового завдання: ");
                        String desc = scanner.nextLine().trim();
                        int newId = dao.addTaskForEmployee(desc, empId);
                        System.out.println("Завдання #" + newId + " успішно додано для співробітника #" + empId + ".");
                    }
                    case "5" -> {
                        System.out.print("Введіть ID співробітника: ");
                        int empId = Integer.parseInt(scanner.nextLine().trim());
                        System.out.println("\n=== Завдання співробітника #" + empId + " ===");
                        printTasks(dao.getTasksByEmployee(empId));
                    }
                    case "6" -> {
                        System.out.print("Введіть ID співробітника для видалення: ");
                        int empId = Integer.parseInt(scanner.nextLine().trim());
                        boolean deleted = dao.deleteEmployee(empId);
                        if (deleted) {
                            System.out.println("Співробітника #" + empId + " (та його завдання) видалено.");
                        } else {
                            System.out.println("Співробітника #" + empId + " не знайдено.");
                        }
                    }
                    case "0" -> running = false;
                    default -> System.out.println("Невірний вибір.");
                }
            }
        } catch (Exception e) {
            System.err.println("Помилка роботи з базою даних: " + e.getMessage());
        }
    }

    private static void printMenu() {
        System.out.println("\n--- МЕНЮ РОБОТИ З БД ---");
        System.out.println("1. Отримати список всіх співробітників");
        System.out.println("2. Отримати список всіх завдань");
        System.out.println("3. Отримати список співробітників зазначеного відділу");
        System.out.println("4. Додати завдання для співробітника");
        System.out.println("5. Отримати список завдань зазначеного співробітника");
        System.out.println("6. Видалити співробітника");
        System.out.println("0. Вихід");
        System.out.print("Ваш вибір: ");
    }

    private static void printEmployees(List<Employee> employees) {
        if (employees.isEmpty()) {
            System.out.println("Записів не знайдено.");
            return;
        }
        employees.forEach(System.out::println);
    }

    private static void printTasks(List<TaskItem> tasks) {
        if (tasks.isEmpty()) {
            System.out.println("Завдань не знайдено.");
            return;
        }
        tasks.forEach(System.out::println);
    }
}
