import java.time.LocalDate;

public class Task {
    private int id;
    private String title;
    private String details;   
    private LocalDate dueDate;
    private String username;

    public Task() {
    }

    public Task(String title, String details, LocalDate dueDate, String username) {
        this.title = title;
        this.details = details;
        this.dueDate = dueDate;
        this.username = username;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
