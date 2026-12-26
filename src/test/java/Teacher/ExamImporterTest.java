package Teacher;

import static org.junit.jupiter.api.Assertions.*;

import Database.TestDb;
import Utils.ExamSchedule;
import Utils.Question;
import java.io.File;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.font.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

class ExamImporterTest {

    @BeforeEach
    void setUp() throws SQLException {
        TestDb.reset();
    }

    @Test
    void importsQuestionsFromRealPdf(@TempDir Path dir) throws Exception {
        File pdf = dir.resolve("exam.pdf").toFile();
        writePdf(pdf, "Unit Test", "1. Value of pi?", "A) 3.14 B) 2.71", "C) 1.41 D) 1.61", "Answer: A",
                "2. 2 + 2?", "A) 3 B) 4 C) 5 D) 6", "Answer: B");
        LocalDateTime start = LocalDateTime.of(2026, 1, 1, 9, 0);

        assertEquals(2, ExamImporter.importPdf(1, "Maths", pdf, new ExamSchedule(start, start.plusMinutes(45))));

        assertEquals("2", TestDb.value("SELECT total_questions FROM EXAM"));
        assertEquals("45", TestDb.value("SELECT duration_minutes FROM EXAM"));
        assertEquals("A", TestDb.value("SELECT correct_option FROM EXAM_QUESTION ORDER BY eq_id"));
    }

    @Test
    void failedImportLeavesNoEmptyExam() throws Exception {
        Question tooLong = new Question("q", "x".repeat(201), "b", "c", "d", "A");
        assertThrows(SQLException.class,
                () -> ExamImporter.save(1, "Bad", "bad.pdf", new ExamSchedule(null, null), List.of(tooLong)));
        assertEquals("0", TestDb.value("SELECT COUNT(*) FROM EXAM"));
    }

    private static void writePdf(File file, String... lines) throws Exception {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            try (PDPageContentStream out = new PDPageContentStream(doc, page)) {
                out.beginText();
                out.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                out.setLeading(16);
                out.newLineAtOffset(50, 700);
                for (String line : lines) {
                    out.showText(line);
                    out.newLine();
                }
                out.endText();
            }
            doc.save(file);
        }
    }
}
