package Teacher;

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

public class TeacherDashboard {

    @FXML private Label welcomeLabel;
    @FXML private VBox examListBox;

    private int teacherId;

    public static void show(int teacherId) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    TeacherDashboard.class.getResource("fxml/TeacherDashboard.fxml")
            );
            Scene sc = new Scene(loader.load());

            TeacherDashboard ctrl = loader.getController();
            ctrl.teacherId = teacherId;
            ctrl.loadTeacherInfo();
            ctrl.loadExams();

            Stage st = new Stage();
            st.setTitle("Teacher Dashboard");
            st.setScene(sc);
            st.show();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void loadTeacherInfo() {
        try (Connection conn = DatabaseConnector.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT teacher_name FROM TEACHER WHERE teacher_id=?"
            );
            ps.setInt(1, teacherId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                welcomeLabel.setText("Welcome, " + rs.getString(1));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void loadExams() {
        examListBox.getChildren().clear();

        try (Connection conn = DatabaseConnector.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT exam_id, exam_title, start_time, end_time FROM EXAM WHERE teacher_id=? ORDER BY exam_id DESC"
            );
            ps.setInt(1, teacherId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("exam_id");
                String title = rs.getString("exam_title");
                Timestamp start = rs.getTimestamp("start_time");
                Timestamp end = rs.getTimestamp("end_time");
                String status = new ExamSchedule(
                        start == null ? null : start.toLocalDateTime(),
                        end == null ? null : end.toLocalDateTime()).status(LocalDateTime.now());

                Button b = new Button(id + " - " + title + " (" + status + ")");
                b.setStyle("-fx-padding: 6px; -fx-font-size: 14px; -fx-background-color:#ecf0f1;");

                examListBox.getChildren().add(b);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void openCreateExam() {
        CreateExam.show(teacherId, this::loadExams);
    }

    @FXML
    private void openUploadPDF() {
        UploadPDF.show(teacherId, this::loadExams);
    }

    @FXML
    private void openResults() {
        TeacherResults.show(teacherId);
    }
}
