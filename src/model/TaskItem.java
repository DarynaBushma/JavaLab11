package model;

public class TaskItem {
    private final int taskId;
    private final String description;
    private final int employeeId;
    private final String employeeName;

    public TaskItem(int taskId, String description, int employeeId, String employeeName) {
        this.taskId = taskId;
        this.description = description;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
    }

    @Override
    public String toString() {
        return String.format("Завдання #%-3d | %-38s | Виконавець [%d]: %s",
                taskId, description, employeeId, employeeName);
    }
}
