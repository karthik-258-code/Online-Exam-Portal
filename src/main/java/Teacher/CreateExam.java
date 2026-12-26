package Teacher;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.time.*;
import java.time.format.DateTimeParseException;

import Utils.ExamSchedule;

public class CreateExam {

    @FXML private TextField titleField;
    @FXML private Button selectPdfBtn;
    @FXML private Label pdfLabel;
    @FXML private DatePicker datePicker;
    @FXML private TextField timeField;
    @FXML private TextField durationField;
    @FXML private Label statusLabel;

    private File selectedPDF;
    private int teacherId;

    public static void show(int teacherId, Runnable onClose) {
        try {
            FXMLLoader loader = new FXMLLoader(
                CreateExam.class.getResource("fxml/CreateExam.fxml")
            );
            Scene sc = new Scene(loader.load());

            CreateExam ctrl = loader.getController();
            ctrl.teacherId = teacherId;

            Stage st = new Stage();
            st.setTitle("Create Exam");
            st.setScene(sc);
            st.setOnHidden(e -> onClose.run());
            st.show();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void initialize() {
        selectPdfBtn.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF", "*.pdf"));
            selectedPDF = fc.showOpenDialog(null);
            if (selectedPDF != null)
                pdfLabel.setText(selectedPDF.getName());
        });
    }

    @FXML
    private void createExam() {
        try {
            if (titleField.getText().trim().isEmpty()) {
                statusLabel.setText("Enter title"); return;
            }
            if (selectedPDF == null) {
                statusLabel.setText("Select PDF"); return;
            }
            if (datePicker.getValue() == null) {
                statusLabel.setText("Select exam date"); return;
            }

            LocalTime time;
            int duration;
            try {
                time = LocalTime.parse(timeField.getText().trim());
            } catch (DateTimeParseException ex) {
                statusLabel.setText("Start time must look like 09:30"); return;
            }
            try {
                duration = Integer.parseInt(durationField.getText().trim());
            } catch (NumberFormatException ex) {
                duration = 0;
            }
            if (duration <= 0) {
                statusLabel.setText("Duration must be a whole number of minutes"); return;
            }

            LocalDateTime start = LocalDateTime.of(datePicker.getValue(), time);
            ExamSchedule schedule = new ExamSchedule(start, start.plusMinutes(duration));

            int count = ExamImporter.importPdf(teacherId, titleField.getText().trim(), selectedPDF, schedule);
            statusLabel.setText("Exam created with " + count + " questions!");

        } catch (Exception ex) {
            ex.printStackTrace();
            statusLabel.setText("Error: " + ex.getMessage());
        }
    }
}
