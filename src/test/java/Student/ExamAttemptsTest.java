package Student;

import static org.junit.jupiter.api.Assertions.*;

import Database.TestDb;
import Utils.ExamSchedule;
import java.sql.SQLException;
import java.time.LocalDateTime;
import org.junit.jupiter.api.*;

class ExamAttemptsTest {

    private static final ExamSchedule OPEN = new ExamSchedule(null, null);

    @BeforeEach
    void setUp() throws SQLException {
        TestDb.reset();
        TestDb.update("INSERT INTO EXAM (exam_id, teacher_id, exam_title) VALUES (1, 1, 'Maths')");
    }

    @Test
    void refusesOutsideTheExamWindow() throws SQLException {
        LocalDateTime now = LocalDateTime.now();
        assertNotNull(ExamAttempts.begin(1, 1, new ExamSchedule(now.plusHours(1), now.plusHours(2))));
        assertNotNull(ExamAttempts.begin(1, 1, new ExamSchedule(now.minusHours(2), now.minusHours(1))));
        assertEquals("0", TestDb.value("SELECT COUNT(*) FROM STUDENT_EXAM"));
    }

    @Test
    void allowsReopeningUntilSubmittedThenRefuses() throws SQLException {
        assertNull(ExamAttempts.begin(1, 1, OPEN));
        assertNull(ExamAttempts.begin(1, 1, OPEN));
        ExamAttempts.submit(1, 1, 3, 4, false);

        assertNotNull(ExamAttempts.begin(1, 1, OPEN));
        assertThrows(SQLException.class, () -> ExamAttempts.submit(1, 1, 4, 4, false));
        assertEquals("75", TestDb.value("SELECT CAST(percentage AS INT) FROM RESULT"));
        assertEquals("1", TestDb.value("SELECT COUNT(*) FROM RESULT"));
        assertNull(ExamAttempts.begin(2, 1, OPEN), "another student is not affected");
    }
}
