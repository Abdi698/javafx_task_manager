import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.sql.*;
import java.util.regex.Pattern;

public class SignupForm extends Application {

    private TextField firstNameField = new TextField();
    private TextField middleNameField = new TextField();
    private TextField lastNameField = new TextField();
    private TextField usernameField = new TextField();
    private PasswordField passwordField = new PasswordField();
    private TextField emailField = new TextField();

    @Override
    public void start(Stage primaryStage) {
        // --- Modern Color Palette ---
        // Primary Blue: #007bff (A vibrant, common modern blue)
        // Background Light Gray: #f8f9fa
        // Text Dark Gray: #495057

        // Title
        Label titleLabel = new Label("Create Your Account");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28)); // Slightly more common modern font
        titleLabel.setTextFill(Color.web("#007bff")); // Primary Blue

        Label mottoLabel = new Label("Plan Smart. Work Smart.");
        mottoLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 16));
        mottoLabel.setTextFill(Color.web("#6c757d")); // Muted Gray

        VBox titleBox = new VBox(5, titleLabel, mottoLabel);
        titleBox.setAlignment(Pos.CENTER);

        // Input Grid
        GridPane pane = new GridPane();
        pane.setVgap(15); // Increased gap for airier look
        pane.setHgap(10);
        pane.setAlignment(Pos.CENTER);
        pane.setPadding(new Insets(10, 0, 10, 0)); // Added internal padding

        addStyledField(pane, "First Name:", firstNameField, 0);
        addStyledField(pane, "Middle Name:", middleNameField, 1);
        addStyledField(pane, "Last Name:", lastNameField, 2);
        addStyledField(pane, "Username:", usernameField, 3);
        addStyledField(pane, "Password:", passwordField, 4);
        addStyledField(pane, "Email:", emailField, 5);

        // Register button
        Button registerBtn = new Button("Register");
        registerBtn.setPrefWidth(250); // Wider button
        registerBtn.setPrefHeight(40);
        registerBtn.setStyle(
            // Modern button style: primary blue, white text, subtle hover/focus effects implied by flat design
            "-fx-background-color: #007bff; " +
            "-fx-text-fill: white; " +
            "-fx-font-weight: bold; " +
            "-fx-font-size: 16px; " +
            "-fx-background-radius: 8;" // Rounded corners
        );
        registerBtn.setOnAction(e -> registerUser());

        // Login link
        Label loginLabel = new Label("Already have an account? Login");
        loginLabel.setTextFill(Color.web("#007bff"));
        loginLabel.setFont(Font.font("Arial", 14));
        loginLabel.setStyle("-fx-underline: true; -fx-cursor: hand;");
        loginLabel.setOnMouseClicked((MouseEvent e) -> openLoginForm());

        VBox layout = new VBox(30, titleBox, pane, registerBtn, loginLabel); // Increased spacing
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setPadding(new Insets(40)); // Increased padding around the edge
        layout.setStyle("-fx-background-color: #f8f9fa;"); // Very light background

        Scene scene = new Scene(layout, 550, 600); // Slightly larger window
        primaryStage.setScene(scene);
        primaryStage.setTitle("User Registration"); // Slightly more professional title
        primaryStage.show();
    }

    private void addStyledField(GridPane pane, String labelText, Control field, int rowIndex) {
        Label label = new Label(labelText);
        label.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 14));
        label.setTextFill(Color.web("#495057")); // Darker text for contrast
        field.setPrefWidth(250);
        field.setPrefHeight(35); // Taller input fields
        
        // Modern input field style: subtle border, white background, larger padding
        field.setStyle(
            "-fx-background-color: white; " +
            "-fx-border-color: #ced4da; " + // Light gray border
            "-fx-border-width: 1; " +
            "-fx-background-radius: 6; " + // Rounded corners
            "-fx-border-radius: 6; " +
            "-fx-padding: 8;" // Increased internal padding
        );

        pane.add(label, 0, rowIndex);
        pane.add(field, 1, rowIndex);
    }
// ... [Remaining methods: registerUser, openLoginForm, isValidEmail, clearFields, showAlert, main]
// The remaining methods below are unchanged from your original code.

    private void registerUser() {
        String firstName = firstNameField.getText().trim();
        String middleName = middleNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        String email = emailField.getText().trim();

        if (firstName.isEmpty() || lastName.isEmpty() || username.isEmpty() || password.isEmpty() || email.isEmpty()) {
            showAlert("Validation Error", "Please fill in all required fields.");
            return;
        }

        if (!isValidEmail(email)) {
            showAlert("Invalid Email", "Please enter a valid email address.");
            return;
        }

        String sql = "INSERT INTO Users (FirstName, MiddleName, LastName, Username, Password, Email) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection("jdbc:derby://localhost:1527/Task", "ab", "ab");
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, firstName);
            ps.setString(2, middleName);
            ps.setString(3, lastName);
            ps.setString(4, username);
            ps.setString(5, password);
            ps.setString(6, email);
            ps.executeUpdate();

            showAlert("Success", "User registered successfully!");
            clearFields();

        } catch (SQLIntegrityConstraintViolationException e) {
            showAlert("Username Taken", "This username is already in use. Please choose another.");
        } catch (SQLException e) {
            showAlert("Database Error", e.getMessage());
            e.printStackTrace();
        }
    }

    private void openLoginForm() {
        try {
            // Note: This requires a LoginForm class to exist and extend Application
            // If LoginForm is not available, this will throw a ClassNotFoundException.
            // For a complete modernization, consider replacing the 'new LoginForm().start(new Stage());'
            // with a proper mechanism if the LoginForm is not provided.
            new LoginForm().start(new Stage()); 
        } catch (Exception e) {
            showAlert("Error", "Could not open login form. (Is LoginForm class available?)");
            e.printStackTrace();
        }
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";
        return Pattern.matches(emailRegex, email);
    }

    private void clearFields() {
        firstNameField.clear();
        middleNameField.clear();
        lastNameField.clear();
        usernameField.clear();
        passwordField.clear();
        emailField.clear();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}