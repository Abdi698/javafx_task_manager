import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.time.Clock;
public class TaskDAO {

    private static final String DB_URL = "jdbc:derby://localhost:1527/Task";
    private static final String DB_USER = "ab";
    private static final String DB_PASSWORD = "ab";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    public void addTask(Task task) {
        String sql = "INSERT INTO TASKS (TITLE, DETAILS, DUE_DATE, USERNAME) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, task.getTitle());
            stmt.setString(2, task.getDetails());
            stmt.setDate(3, Date.valueOf(task.getDueDate()));
            stmt.setString(4, task.getUsername());
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Task> getTasksByUser(String username) {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT ID, TITLE, DETAILS, DUE_DATE, USERNAME FROM TASKS WHERE USERNAME = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Task task = new Task();
                task.setId(rs.getInt("ID"));
                task.setTitle(rs.getString("TITLE"));
                task.setDetails(rs.getString("DETAILS"));

                Date due = rs.getDate("DUE_DATE");
                if (due != null) {
                    task.setDueDate(due.toLocalDate());
                }

                task.setUsername(rs.getString("USERNAME"));
                tasks.add(task);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tasks;
    }

    public void updateTask(Task task) {
        String sql = "UPDATE TASKS SET TITLE = ?, DETAILS = ?, DUE_DATE = ? WHERE ID = ? AND USERNAME = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, task.getTitle());
            stmt.setString(2, task.getDetails());
            stmt.setDate(3, Date.valueOf(task.getDueDate()));
            stmt.setInt(4, task.getId());
            stmt.setString(5, task.getUsername());
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteTask(Task task) {
        String sql = "DELETE FROM TASKS WHERE ID = ? AND USERNAME = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, task.getId());
            stmt.setString(2, task.getUsername());
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
