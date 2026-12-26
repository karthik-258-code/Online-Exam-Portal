package Utils;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class QuestionParserTest {

    @ParameterizedTest
    @ValueSource(strings = {"Answer: B", "Answer:B", "answer: b", "ANSWER - (B)", "Answer B"})
    void readsAnswerInCommonStyles(String answer) {
        List<Question> qs = QuestionParser.parse("1. Capital of France?\nA) Rome B) Paris C) Oslo D) Bern\n" + answer);
        assertEquals(List.of(new Question("Capital of France?", "Rome", "Paris", "Oslo", "Bern", "B")), qs);
    }

    @Test
    void ignoresHeadingAndPageFooter() {
        List<Question> qs = QuestionParser.parse("""
                Unit Test
                1. One? A) a B) b C) c D) d Answer: A
                Page 1
                2. Two? A) a B) b C) c D) d Answer: D
                """);
        assertEquals(2, qs.size());
        assertEquals("D", qs.get(1).correct());
    }

    @Test
    void keepsDecimalsInsideQuestions() {
        Question q = QuestionParser.parse("1. Is pi\n3.14? A) 1.5 B) b C) c D) d\nAnswer: C").get(0);
        assertEquals("Is pi 3.14?", q.text());
        assertEquals("1.5", q.a());
    }

    @Test
    void acceptsBracketedOptions() {
        Question q = QuestionParser.parse("1. Pick (A) one (B) two (C) three (D) four Answer: C").get(0);
        assertEquals(new Question("Pick", "one", "two", "three", "four", "C"), q);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "2. No answer? A) a B) b C) c D) d",
        "2. Missing option? A) a B) b C) c Answer: A",
        "2. Bad answer? A) a B) b C) c D) d Answer: E",
        "2. Joined? A) a B) b C) c D) d Answer: A 3. Next? A) a B) b C) c D) d Answer: B"
    })
    void namesTheBadQuestionInsteadOfGuessing(String bad) {
        var e = assertThrows(IllegalArgumentException.class,
                () -> QuestionParser.parse("1. Ok? A) a B) b C) c D) d Answer: A\n" + bad));
        assertTrue(e.getMessage().startsWith("Question 2 "), e.getMessage());
    }

    @Test
    void rejectsTextWithoutQuestions() {
        assertThrows(IllegalArgumentException.class, () -> QuestionParser.parse("Hello"));
    }
}
