package dao;

import db.DatabaseConnection;
import model.Employee;
import model.TaskItem;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CompanyDao {
    private final DatabaseConnection dbConnection;

    public CompanyDao(DatabaseConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    public void initializeDatabase() throws SQLException, IOException {
        try (Connection conn = dbConnection.getConnection()) {
            executeSqlScript(conn, "schema.sql");
            if (isTableEmpty(conn, "departments")) {
                executeSqlScript(conn, "data.sql");
            }
        }
    }

    private boolean isTableEmpty(Connection conn, String tableName) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + tableName;
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }

    private void executeSqlScript(Connection conn, String resourceName) throws IOException, SQLException {
        try (InputStream is = CompanyDao.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (is == null) {
                throw new IOException("SQL-файл не знайдено: " + resourceName);
            }
            String sql = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            for (String statement : sql.split(";")) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty()) {
                    try (Statement stmt = conn.createStatement()) {
                        stmt.execute(trimmed);
                    }
                }
            }
        }
    }

    public List<Employee> getAllEmployees() throws SQLException {
        String sql = """
                SELECT e.employee_id, e.last_name, e.first_name, e.position, e.department_id, d.name AS department_name
                FROM employees e
                JOIN departments d ON e.department_id = d.department_id
                ORDER BY e.employee_id
                """;
        List<Employee> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapEmployee(rs));
            }
        }
        return list;
    }

    public List<TaskItem> getAllTasks() throws SQLException {
        String sql = """
                SELECT t.task_id, t.description, t.employee_id, e.last_name || ' ' || e.first_name AS emp_name
                FROM tasks t
                JOIN employees e ON t.employee_id = e.employee_id
                ORDER BY t.task_id
                """;
        List<TaskItem> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapTask(rs));
            }
        }
        return list;
    }

    public List<Employee> getEmployeesByDepartment(int departmentId) throws SQLException {
        String sql = """
                SELECT e.employee_id, e.last_name, e.first_name, e.position, e.department_id, d.name AS department_name
                FROM employees e
                JOIN departments d ON e.department_id = d.department_id
                WHERE e.department_id = ?
                ORDER BY e.employee_id
                """;
        List<Employee> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapEmployee(rs));
                }
            }
        }
        return list;
    }

    public int addTaskForEmployee(String description, int employeeId) throws SQLException {
        String sql = "INSERT INTO tasks (description, employee_id) VALUES (?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, description);
            ps.setInt(2, employeeId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    public List<TaskItem> getTasksByEmployee(int employeeId) throws SQLException {
        String sql = """
                SELECT t.task_id, t.description, t.employee_id, e.last_name || ' ' || e.first_name AS emp_name
                FROM tasks t
                JOIN employees e ON t.employee_id = e.employee_id
                WHERE t.employee_id = ?
                ORDER BY t.task_id
                """;
        List<TaskItem> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapTask(rs));
                }
            }
        }
        return list;
    }

    public boolean deleteEmployee(int employeeId) throws SQLException {
        String sql = "DELETE FROM employees WHERE employee_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            return ps.executeUpdate() > 0;
        }
    }

    private Employee mapEmployee(ResultSet rs) throws SQLException {
        return new Employee(
                rs.getInt("employee_id"),
                rs.getString("last_name"),
                rs.getString("first_name"),
                rs.getString("position"),
                rs.getInt("department_id"),
                rs.getString("department_name")
        );
    }

    private TaskItem mapTask(ResultSet rs) throws SQLException {
        return new TaskItem(
                rs.getInt("task_id"),
                rs.getString("description"),
                rs.getInt("employee_id"),
                rs.getString("emp_name")
        );
    }
}
