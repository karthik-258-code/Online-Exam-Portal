package Teacher;

import Database.DatabaseConnector;
import Utils.ExamSchedule;
import Utils.Question;
import Utils.QuestionParser;
import java.io.File;
import java.io.IOException;
import java.sql.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

/** Turns a question PDF into an exam. */
final class ExamImporter {

    private ExamImporter() {
    }

    /** Saves the exam and all its questions together, or nothing at all. Returns the question count. */
    static int importPdf(int teacherId, String title, File pdf, ExamSchedule schedule)
            throws IOException, SQLException {
        List<Question> questions;
        try (PDDocument doc = Loader.loadPDF(pdf)) {
            questions = QuestionParser.parse(new PDFTextStripper().getText(doc));
        }
        save(teacherId, title, pdf.getName(), schedule, questions);
        return questions.size();
    }

    static int save(int teacherId, String title, String pdfName, ExamSchedule schedule, List<Question> questions)
            throws SQLException {
        try (Connection conn = DatabaseConnector.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int examId = insertExam(conn, teacherId, title, pdfName, schedule, questions.size());
                insertQuestions(conn, examId, questions);
                conn.commit();
                return examId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private static int insertExam(Connection conn, int teacherId, String title, String pdfName,
                                  ExamSchedule schedule, int totalQuestions) throws SQLException {
        String sql = """
            INSERT INTO EXAM (exam_id, teacher_id, exam_title, pdf_name, total_questions,
                              start_time, end_time, duration_minutes, status)
            VALUES (EXAM_SEQ.NEXTVAL, ?, ?, ?, ?, ?, ?, ?, 'Scheduled')
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql, new String[]{"EXAM_ID"})) {
            LocalDateTime start = schedule.start();
            LocalDateTime end = schedule.end();
            ps.setInt(1, teacherId);
            ps.setString(2, title);
            ps.setString(3, pdfName);
            ps.setInt(4, totalQuestions);
            ps.setTimestamp(5, start == null ? null : Timestamp.valueOf(start));
            ps.setTimestamp(6, end == null ? null : Timestamp.valueOf(end));
            if (start == null || end == null) {
                ps.setNull(7, Types.NUMERIC);
            } else {
                ps.setLong(7, Duration.between(start, end).toMinutes());
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private static void insertQuestions(Connection conn, int examId, List<Question> questions) throws SQLException {
        String sql = """
            INSERT INTO EXAM_QUESTION
            (eq_id, exam_id, question_text, option_a, option_b, option_c, option_d, correct_option)
            VALUES (EXAM_Q_SEQ.NEXTVAL, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Question q : questions) {
                ps.setInt(1, examId);
                ps.setString(2, q.text());
                ps.setString(3, q.a());
                ps.setString(4, q.b());
                ps.setString(5, q.c());
                ps.setString(6, q.d());
                ps.setString(7, q.correct());
                ps.executeUpdate();
            }
        }
    }
}
