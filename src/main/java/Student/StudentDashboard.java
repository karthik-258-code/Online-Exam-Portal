package Student;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.sql.*;
import java.time.LocalDateTime;
import Database.DatabaseConnector;
import Utils.ExamSchedule;

public class StudentDashboard {

    @FXML private Label welcomeLabel;
    @FXML private VBox examListBox;

    private int studentId;

    public static void show(int studentId) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    StudentDashboard.class.getResource("fxml/StudentDashboard.fxml")
            );
            Scene sc = new Scene(loader.load(), 480, 420);

            StudentDashboard ctrl = loader.getController();
            ctrl.studentId = studentId;
            ctrl.loadStudentInfo();
            ctrl.loadExams();

            Stage st = new Stage();
            st.setTitle("Student Dashboard");
            st.setScene(sc);
            st.show();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void loadStudentInfo() {
        try (Connection conn = DatabaseConnector.getConnection()) {

            PreparedStatement ps = conn.prepareStatement(
                "SELECT student_name FROM STUDENT WHERE student_id=?"
            );
            ps.setInt(1, studentId);

            ResultSet rs = ps.executeQuery();
            if (rs.next())
                welcomeLabel.setText("Welcome, " + rs.getString(1));

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void loadExams() {
        examListBox.getChildren().clear();

        try (Connection conn = DatabaseConnector.getConnection()) {

            PreparedStatement ps = conn.prepareStatement(
                """
                SELECT e.exam_id, e.exam_title, e.start_time, e.end_time, se.submitted_on
                FROM EXAM e
                LEFT JOIN STUDENT_EXAM se ON se.exam_id = e.exam_id AND se.student_id = ?
                ORDER BY e.exam_id DESC
                """
            );
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int examId = rs.getInt("exam_id");
                String title = rs.getString("exam_title");

                ExamSchedule schedule = new ExamSchedule(
                        AttemptExam.toLocal(rs.getTimestamp("start_time")),
                        AttemptExam.toLocal(rs.getTimestamp("end_time")));
                boolean submitted = rs.getTimestamp("submitted_on") != null;

                Button b = new Button(title + " (" + (submitted
                        ? "Submitted" : schedule.status(LocalDateTime.now())) + ")");
                b.setDisable(submitted);
                b.setStyle("-fx-background-color:#f1f1f1; -fx-padding:8px;");

                b.setOnAction(e -> AttemptExam.show(studentId, examId, this::loadExams));

                examListBox.getChildren().add(b);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void openResults() {
        StudentResults.show(studentId);
    }
}
