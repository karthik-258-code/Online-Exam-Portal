package Student;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

import Database.DatabaseConnector;
import Utils.ExamSchedule;
import Utils.Grading;
import Utils.Question;

public class AttemptExam {

    private static final String[] LETTERS = {"A", "B", "C", "D"};

    @FXML private Label examTitleLabel;
    @FXML private Label questionLabel;
    @FXML private Label timerLabel;

    @FXML private RadioButton optA, optB, optC, optD;
    @FXML private ToggleGroup optionsGroup;

    private int studentId;
    private int examId;
    private ExamSchedule schedule;

    private final List<Question> questions = new ArrayList<>();
    private String[] answers;
    private int current = 0;
    private Timeline timer;

    /** Opens the exam. {@code onClose} runs after the exam window is closed. */
    public static void show(int studentId, int examId, Runnable onClose) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    AttemptExam.class.getResource("fxml/AttemptExam.fxml")
            );
            Scene sc = new Scene(loader.load(), 640, 480);

            AttemptExam ctrl = loader.getController();
            ctrl.studentId = studentId;
            ctrl.examId = examId;

            ctrl.loadExamMeta();
            ctrl.loadQuestions();

            if (ctrl.questions.isEmpty()) {
                new Alert(Alert.AlertType.ERROR, "No questions found!").show();
                return;
            }

            String refusal = ExamAttempts.begin(studentId, examId, ctrl.schedule);
            if (refusal != null) {
                new Alert(Alert.AlertType.WARNING, refusal).show();
                return;
            }

            ctrl.answers = new String[ctrl.questions.size()];
            ctrl.showQuestion(0);
            ctrl.startTimer();

            Stage st = new Stage();
            st.setTitle("Attempt Exam");
            st.setScene(sc);
            st.setOnCloseRequest(e -> {
                e.consume();
                ctrl.confirmClose();
            });
            st.setOnHidden(e -> onClose.run());
            st.show();

        } catch (Exception ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Could not open the exam: " + ex.getMessage()).show();
        }
    }

    private void loadExamMeta() throws SQLException {
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                "SELECT exam_title, start_time, end_time FROM EXAM WHERE exam_id=?")) {
            ps.setInt(1, examId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                throw new SQLException("Exam " + examId + " does not exist");
            }
            examTitleLabel.setText(rs.getString(1));
            schedule = new ExamSchedule(toLocal(rs.getTimestamp(2)), toLocal(rs.getTimestamp(3)));
        }
    }

    static LocalDateTime toLocal(Timestamp t) {
        return t == null ? null : t.toLocalDateTime();
    }

    private void loadQuestions() throws SQLException {
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM EXAM_QUESTION WHERE exam_id=? ORDER BY eq_id")) {
            ps.setInt(1, examId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                questions.add(new Question(
                    rs.getString("question_text"),
                    rs.getString("option_a"),
                    rs.getString("option_b"),
                    rs.getString("option_c"),
                    rs.getString("option_d"),
                    rs.getString("correct_option")
                ));
            }
        }
    }

    private void startTimer() {
        if (schedule.end() == null) {
            timerLabel.setText("No time limit");
            return;
        }
        timer = new Timeline(
            new KeyFrame(Duration.seconds(1), e -> updateTimer())
        );
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
        updateTimer();
    }

    private void updateTimer() {
        long s = java.time.Duration.between(LocalDateTime.now(), schedule.end()).toSeconds();

        if (s <= 0) {
            timerLabel.setText("00:00:00");
            submit(true);
            return;
        }

        timerLabel.setText(String.format("%02d:%02d:%02d", s/3600,(s%3600)/60,s%60));
    }

    private void showQuestion(int idx) {
        current = idx;

        Question q = questions.get(idx);
        questionLabel.setText((idx + 1) + ". " + q.text());

        optA.setText(q.a());
        optB.setText(q.b());
        optC.setText(q.c());
        optD.setText(q.d());

        int saved = Arrays.asList(LETTERS).indexOf(answers[idx]);
        optionsGroup.selectToggle(saved < 0 ? null : options().get(saved));
    }

    private List<RadioButton> options() {
        return List.of(optA, optB, optC, optD);
    }

    private void saveAnswer() {
        int selected = options().indexOf(optionsGroup.getSelectedToggle());
        answers[current] = selected < 0 ? null : LETTERS[selected];
    }

    @FXML
    private void nextQ() {
        saveAnswer();
        if (current < questions.size() - 1)
            showQuestion(current + 1);
    }

    @FXML
    private void prevQ() {
        saveAnswer();
        if (current > 0)
            showQuestion(current - 1);
    }

    @FXML
    private void submitExam() {
        submit(false);
    }

    private void confirmClose() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Closing submits your exam. Submit now?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().filter(b -> b == ButtonType.YES).ifPresent(b -> submit(false));
    }

    private void submit(boolean auto) {
        Stage stage = (Stage) examTitleLabel.getScene().getWindow();
        if (stage == null || !stage.isShowing()) return; // time ran out while the close prompt was open

        if (timer != null) timer.stop();
        saveAnswer();

        try {
            int correct = Grading.countCorrect(questions, answers);
            ExamAttempts.submit(studentId, examId, correct, questions.size(), auto);
        } catch (SQLException ex) {
            // Keep the window open so the answers are not lost and Submit can be retried.
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Could not submit: " + ex.getMessage()
                    + "\nYour answers are still here. Try Submit again.").show();
            return;
        }

        new Alert(Alert.AlertType.INFORMATION,
                auto ? "Time is up. Exam submitted!" : "Exam Submitted!").show();
        stage.hide();
    }
}
