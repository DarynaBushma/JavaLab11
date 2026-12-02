package model;

public class Employee {
    private final int employeeId;
    private final String lastName;
    private final String firstName;
    private final String position;
    private final int departmentId;
    private final String departmentName;

    public Employee(int employeeId, String lastName, String firstName, String position, int departmentId, String departmentName) {
        this.employeeId = employeeId;
        this.lastName = lastName;
        this.firstName = firstName;
        this.position = position;
        this.departmentId = departmentId;
        this.departmentName = departmentName;
    }

    @Override
    public String toString() {
        return String.format("ID: %-4d | %-12s %-10s | Посада: %-17s | Відділ [%d]: %s",
                employeeId,
                lastName,
                firstName,
                position != null ? position : "(не вказано)",
                departmentId,
                departmentName != null ? departmentName.trim() : "-");
    }
}
