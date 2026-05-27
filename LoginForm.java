
import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;
import java.sql.*;

public class LoginForm extends Application {
    @Override
    public void start(Stage stage) {
        // Title and welcome
        Text welcomeText = new Text("Welcome !");
        welcomeText.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        welcomeText.setFill(Color.web("#2c3e50"));

        Text motto = new Text("\u201cOrganize today for a better tomorrow\u201d");
        motto.setFont(Font.font("Segoe UI", FontPosture.ITALIC, 16));
        motto.setFill(Color.web("#16a085"));
        motto.setWrappingWidth(360);
        motto.setTextAlignment(TextAlignment.CENTER);
        
        // Form Layout
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(15);
        grid.setAlignment(Pos.CENTER);

        Label userLabel = new Label("Username:");
        userLabel.setFont(Font.font("Roboto", FontWeight.MEDIUM, 14));
        userLabel.setTextFill(Color.web("#34495e"));

        Label passLabel = new Label("Password:");
        passLabel.setFont(Font.font("Roboto", FontWeight.MEDIUM, 14));
        passLabel.setTextFill(Color.web("#34495e"));

        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");

        Button loginBtn = new Button("Login");
        loginBtn.setStyle(
            "-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8;"
        );
        loginBtn.setMinWidth(220);

        Hyperlink signupLink = new Hyperlink("Don't have an account? Signup");
        signupLink.setBorder(Border.EMPTY);
        signupLink.setTextFill(Color.web("#2980b9"));
        signupLink.setFont(Font.font("Arial", FontPosture.REGULAR, 12));

        grid.add(userLabel, 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(passLabel, 0, 1);
        grid.add(passwordField, 1, 1);
        grid.add(loginBtn, 1, 2);
        grid.add(signupLink, 1, 3);

        VBox root = new VBox(20, welcomeText, motto, grid);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.TOP_CENTER);
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #ecf0f1, #bdc3c7);");

        // Event Handlers
        loginBtn.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();

            if (username.isEmpty() || password.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Please enter both username and password").show();
                return;
            }
          
            try (Connection conn = Database.connect();
                 PreparedStatement ps = conn.prepareStatement("SELECT * FROM Users WHERE username = ? AND password = ?")) {
                ps.setString(1, username);
                ps.setString(2, password);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    Session.setCurrentUser(username);
                   new TaskManager().start(new Stage());
                     stage.close();
                } else {
                    new Alert(Alert.AlertType.ERROR, "Login failed. Incorrect username or password.").show();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Database error: " + ex.getMessage()).show();
            }
        });

        signupLink.setOnAction(e -> {
            try {
                new SignupForm().start(new Stage());
                stage.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // Scene setup
        Scene scene = new Scene(root, 460, 400);
        stage.setScene(scene);
        stage.setTitle("Login - Task Manager");
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
