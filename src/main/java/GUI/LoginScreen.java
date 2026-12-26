package GUI;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import Database.DatabaseConnector;
import Utils.PasswordHasher;
import java.sql.*;
import Student.StudentDashboard;
import Teacher.TeacherDashboard;

public class LoginScreen extends Application {

    @Override
    public void start(Stage stage) {
        show(stage);
    }

    /** Also used by logout: JavaFX allows launch() only once per run. */
    static void show(Stage stage) {
        stage.setTitle("Online Exam Portal - Login");

        Label title = new Label("Online Exam Portal");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");

        Button loginBtn = new Button("Login");
        loginBtn.setDefaultButton(true);
        Label status = new Label();
        status.setWrapText(true);

        loginBtn.setOnAction(e -> {
            String user = usernameField.getText().trim();
            String pass = passwordField.getText();
            status.setStyle("-fx-text-fill: red;");

            try {
                String[] auth = authenticateUser(user, pass);
                if (auth == null) {
                    status.setText("Invalid credentials!");
                    return;
                }
                // Open the dashboard first: JavaFX exits when the last window closes.
                openDashboard(auth[0], Integer.parseInt(auth[1]));
                stage.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
                status.setText("Database error: " + ex.getMessage());
            }
        });


        VBox root = new VBox(15, title, usernameField, passwordField, loginBtn, status);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-padding: 30; -fx-background-color: #f4f4f4;");

        stage.setScene(new Scene(root, 400, 300));
        stage.show();
    }

    /** Returns [role, id], or null if the username or password is wrong. */
    static String[] authenticateUser(String username, String password) throws SQLException {
        String[][] roles = {
            {"Student", "SELECT student_id, password FROM STUDENT WHERE username=?"},
            {"Teacher", "SELECT teacher_id, password FROM TEACHER WHERE username=?"},
            {"Admin", "SELECT admin_id, password FROM ADMINS WHERE username=?"},
        };

        try (Connection conn = DatabaseConnector.getConnection()) {
            for (String[] role : roles) {
                try (PreparedStatement ps = conn.prepareStatement(role[1])) {
                    ps.setString(1, username);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next() && PasswordHasher.matches(password, rs.getString(2))) {
                        return new String[]{role[0], rs.getString(1)};
                    }
                }
            }
        }
        return null;
    }

    private static void openDashboard(String role, int id) {
    switch (role) {
        case "Student":
            StudentDashboard.show(id);
            break;
        case "Teacher":
            TeacherDashboard.show(id);
            break;
        case "Admin":
            AdminDashboard.show(id);
            break;
    }
}


    public static void main(String[] args) {
        launch(args);
    }
}
