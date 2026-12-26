package Student;

import Database.DatabaseConnector;
import Utils.ExamSchedule;
import Utils.Grading;
import java.sql.*;
import java.time.LocalDateTime;

/** Enforces the exam window and one attempt per student. */
final class ExamAttempts {

    private ExamAttempts() {
    }

    /**
     * Records that the student opened the exam. Returns null if they may continue,
     * or the reason they may not. An attempt that was never submitted can be reopened.
     */
    static String begin(int studentId, int examId, ExamSchedule schedule) throws SQLException {
        LocalDateTime now = LocalDateTime.now();
        if (!schedule.isOpen(now)) {
            return schedule.status(now).equals("Scheduled")
                    ? "This exam has not started yet." : "This exam is over.";
        }
        try (Connection conn = DatabaseConnector.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT submitted_on FROM STUDENT_EXAM WHERE student_id=? AND exam_id=?")) {
                ps.setInt(1, studentId);
                ps.setInt(2, examId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    return rs.getTimestamp(1) == null ? null : "You have already submitted this exam.";
                }
            }
            try (PreparedStatement ps = conn.prepareStatement("""
                    INSERT INTO STUDENT_EXAM (student_exam_id, student_id, exam_id, started_on)
                    VALUES (STUDENT_EXAM_SEQ.NEXTVAL, ?, ?, ?)
                    """)) {
                ps.setInt(1, studentId);
                ps.setInt(2, examId);
                ps.setTimestamp(3, Timestamp.valueOf(now));
                ps.executeUpdate();
            }
        }
        return null;
    }

    /** Closes the attempt and stores its result in one transaction. */
    static void submit(int studentId, int examId, int correct, int total, boolean auto) throws SQLException {
        try (Connection conn = DatabaseConnector.getConnection()) {
            conn.setAutoCommit(false);
            try {
                closeAttempt(conn, studentId, examId, auto);
                insertResult(conn, studentId, examId, correct, total);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private static void closeAttempt(Connection conn, int studentId, int examId, boolean auto) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("""
                UPDATE STUDENT_EXAM SET submitted_on=?, auto_submitted=?
                WHERE student_id=? AND exam_id=? AND submitted_on IS NULL
                """)) {
            ps.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            ps.setString(2, auto ? "Y" : "N");
            ps.setInt(3, studentId);
            ps.setInt(4, examId);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("This exam was already submitted");
            }
        }
    }

    private static void insertResult(Connection conn, int studentId, int examId, int correct, int total)
            throws SQLException {
        double percentage = Grading.percentage(correct, total);
        try (PreparedStatement ps = conn.prepareStatement("""
                INSERT INTO RESULT
                (result_id, student_id, exam_id, total_questions, correct_answers, score, percentage, grade)
                VALUES (RESULT_SEQ.NEXTVAL, ?, ?, ?, ?, ?, ?, ?)
                """)) {
            ps.setInt(1, studentId);
            ps.setInt(2, examId);
            ps.setInt(3, total);
            ps.setInt(4, correct);
            ps.setDouble(5, correct);
            ps.setDouble(6, percentage);
            ps.setString(7, Grading.grade(percentage));
            ps.executeUpdate();
        }
    }
}
