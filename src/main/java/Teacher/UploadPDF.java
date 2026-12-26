package Teacher;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.stage.Stage;
import javafx.stage.FileChooser;
import javafx.scene.control.*;

import java.io.File;

import Utils.ExamSchedule;

public class UploadPDF {

    @FXML private TextField examTitleField;
    @FXML private Button selectPdfBtn;
    @FXML private Button uploadBtn;
    @FXML private Label pdfNameLabel;
    @FXML private Label statusLabel;

    private File selectedPDF;
    private int teacherId;

    // ------------------------- SHOW SCREEN ----------------------------- //

    public static void show(int teacherId, Runnable onClose) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    UploadPDF.class.getResource("fxml/UploadPDF.fxml")
            );

            Parent root = loader.load();
            UploadPDF controller = loader.getController();
            controller.teacherId = teacherId;

            Stage stage = new Stage();
            stage.setTitle("Upload PDF - Create Exam");
            stage.setScene(new Scene(root));
            stage.setOnHidden(e -> onClose.run());
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ------------------------- INITIALIZE UI --------------------------- //

    @FXML
    private void initialize() {

        // SELECT PDF
        selectPdfBtn.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
            selectedPDF = chooser.showOpenDialog(null);

            if (selectedPDF != null) {
                pdfNameLabel.setText("Selected: " + selectedPDF.getName());
                statusLabel.setText("");
            }
        });

        // UPLOAD PDF
        uploadBtn.setOnAction(e -> {
            if (selectedPDF == null) {
                statusLabel.setText("⚠ Please select a PDF");
                return;
            }
            if (examTitleField.getText().trim().isEmpty()) {
                statusLabel.setText("⚠ Please enter exam title");
                return;
            }

            processPDF();
        });
    }

    // ---------------------------- PROCESS PDF ------------------------------- //

    private void processPDF() {
        try {
            // No schedule: the exam is open at any time and has no time limit.
            int count = ExamImporter.importPdf(teacherId, examTitleField.getText().trim(),
                    selectedPDF, new ExamSchedule(null, null));

            statusLabel.setStyle("-fx-text-fill: green;");
            statusLabel.setText("✔ Successfully uploaded " + count + " questions!");

        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("❌ Error: " + e.getMessage());
        }
    }
}
