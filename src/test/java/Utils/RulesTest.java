package Utils;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class RulesTest {

    private static Question answer(String correct) {
        return new Question("q", "a", "b", "c", "d", correct);
    }

    @Test
    void scoresEachQuestionAgainstItsOwnAnswer() {
        List<Question> qs = List.of(answer("A"), answer("B"), answer("B"), answer("D"));
        assertEquals(2, Grading.countCorrect(qs, new String[]{"A", "B", null, "B"}));
    }

    @Test
    void gradesAtTheBoundaries() {
        assertEquals("A", Grading.grade(80));
        assertEquals("B", Grading.grade(79.99));
        assertEquals("B", Grading.grade(60));
        assertEquals("C", Grading.grade(59.99));
    }

    @Test
    void examIsOpenFromStartUntilEnd() {
        LocalDateTime start = LocalDateTime.of(2026, 1, 1, 9, 0);
        ExamSchedule s = new ExamSchedule(start, start.plusMinutes(30));
        assertEquals("Scheduled", s.status(start.minusSeconds(1)));
        assertEquals("Ongoing", s.status(start));
        assertEquals("Completed", s.status(start.plusMinutes(30)));
        assertTrue(new ExamSchedule(null, null).isOpen(start));
    }

    @Test
    void passwordHashesAreSaltedAndVerifiable() {
        String hash = PasswordHasher.hash("secret");
        assertNotEquals(hash, PasswordHasher.hash("secret"));
        assertTrue(PasswordHasher.matches("secret", hash));
        assertFalse(PasswordHasher.matches("Secret", hash));
        assertFalse(PasswordHasher.matches("secret", "secret"));
    }
}
