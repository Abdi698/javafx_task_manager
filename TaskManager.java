import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class TaskManager extends Application {

    private TaskDAO taskDAO = new TaskDAO();
    private ObservableList<Task> taskList = FXCollections.observableArrayList();
    private TableView<Task> taskTable;

    @Override
    public void start(Stage primaryStage) {
        // Header Section
        Label header = new Label("📋 Task Manager");
        header.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label userLabel = new Label("👤 Logged in as: " + Session.getCurrentUser());
        userLabel.setStyle("-fx-text-fill: #34495e; -fx-font-style: italic;");

        Button logoutButton = new Button("🔓 Logout");
        logoutButton.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white;");
        logoutButton.setOnAction(e -> {
            Session.setCurrentUser(null);
            primaryStage.close();
            new LoginForm().start(new Stage());
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox topBar = new HBox(10, header, spacer, userLabel, logoutButton);
        topBar.setPadding(new Insets(10));
        topBar.setAlignment(Pos.CENTER_LEFT);

        // Task Form
        TextField titleField = new TextField();
        titleField.setPromptText("Task Title");

        TextArea detailsArea = new TextArea();
        detailsArea.setPromptText("Task Details");
        detailsArea.setPrefRowCount(3);

        DatePicker dueDatePicker = new DatePicker(LocalDate.now());

        Button addButton = new Button("➕ Add Task");
        addButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");
        addButton.setOnAction(e -> {
            String title = titleField.getText().trim();
            String details = detailsArea.getText().trim();
            LocalDate dueDate = dueDatePicker.getValue();
          /*  if(dueDatePicker<=){
                
            }*/
            String username = Session.getCurrentUser();
            
            if (title.isEmpty() || details.isEmpty() || dueDate == null) {
                showAlert("Validation Error", "Please fill all required fields.");
                return;
            }

            Task task = new Task();
            task.setTitle(title);
            task.setDetails(details);
            task.setDueDate(dueDate);
            task.setUsername(username);

            taskDAO.addTask(task);

            titleField.clear();
            detailsArea.clear();
            dueDatePicker.setValue(LocalDate.now());

            loadTasks();
        });

        VBox formBox = new VBox(10,
                new Label("📌 New Task"),
                titleField, detailsArea, dueDatePicker, addButton
        );
        formBox.setPadding(new Insets(15));
        formBox.setStyle("-fx-background-color: #ecf0f1; -fx-border-color: #bdc3c7; -fx-border-radius: 5px; -fx-background-radius: 5px;");

        // Task Table
        taskTable = new TableView<>();
        taskTable.setPrefHeight(300);
        taskTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Task, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));

        TableColumn<Task, String> detailsCol = new TableColumn<>("Details");
        detailsCol.setCellValueFactory(new PropertyValueFactory<>("details"));

        TableColumn<Task, LocalDate> dateCol = new TableColumn<>("Due Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("dueDate"));

        taskTable.getColumns().addAll(titleCol, detailsCol, dateCol);
        taskTable.setItems(taskList);

        // Action Buttons
        Button viewButton = new Button("👁 View");
        viewButton.setOnAction(e -> {
            Task selected = taskTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("No Selection", "Please select a task to view.");
                return;
            }
            showAlert("Task Details", "Title: " + selected.getTitle()
                    + "\nDetails: " + selected.getDetails()
                    + "\nDue Date: " + selected.getDueDate());
        });

        Button editButton = new Button("✏ Edit");
        editButton.setOnAction(e -> {
            Task selected = taskTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("No Selection", "Please select a task to edit.");
                return;
            }

            Dialog<Task> dialog = new Dialog<>();
            dialog.setTitle("Edit Task");
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

            TextField titleInput = new TextField(selected.getTitle());
            TextArea detailInput = new TextArea(selected.getDetails());
            detailInput.setPrefRowCount(3);
            DatePicker dueInput = new DatePicker(selected.getDueDate());

            VBox box = new VBox(10,
                    new Label("Title:"), titleInput,
                    new Label("Details:"), detailInput,
                    new Label("Due Date:"), dueInput
            );
            box.setPadding(new Insets(10));
            dialog.getDialogPane().setContent(box);

            dialog.setResultConverter(button -> {
                if (button == ButtonType.OK) {
                    selected.setTitle(titleInput.getText().trim());
                    selected.setDetails(detailInput.getText().trim());
                    selected.setDueDate(dueInput.getValue());
                    return selected;
                }
                return null;
            });

            Optional<Task> result = dialog.showAndWait();
            result.ifPresent(task -> {
                taskDAO.updateTask(task);
                loadTasks();
            });
        });

        Button deleteButton = new Button("🗑 Delete");
        deleteButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        deleteButton.setOnAction(e -> {
            Task selected = taskTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("No Selection", "Please select a task to delete.");
                return;
            }

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Are you sure you want to delete task '" + selected.getTitle() + "'?");
            Optional<ButtonType> result = confirm.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                taskDAO.deleteTask(selected);
                loadTasks();
            }
        });

        HBox actionBox = new HBox(10, viewButton, editButton, deleteButton);
        actionBox.setPadding(new Insets(10));
        actionBox.setAlignment(Pos.CENTER_RIGHT);

        VBox mainBox = new VBox(20, topBar, formBox, taskTable, actionBox);
        mainBox.setPadding(new Insets(20));
        mainBox.setStyle("-fx-background-color: #fdfefe;");

        Scene scene = new Scene(mainBox, 800, 650);
        primaryStage.setTitle("Task Manager - " + Session.getCurrentUser());
        primaryStage.setScene(scene);
        primaryStage.show();

        loadTasks();
    }

    private void loadTasks() {
        taskList.clear();
        String currentUser = Session.getCurrentUser();
        List<Task> tasks = taskDAO.getTasksByUser(currentUser);
        taskList.addAll(tasks);
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
