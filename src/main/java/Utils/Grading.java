package Utils;

import java.util.List;

public final class Grading {

    private Grading() {
    }

    /** Counts correct answers. {@code answers[i]} belongs to question i and is null if skipped. */
    public static int countCorrect(List<Question> questions, String[] answers) {
        int correct = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (questions.get(i).correct().equals(answers[i])) {
                correct++;
            }
        }
        return correct;
    }

    public static double percentage(int correct, int total) {
        return correct * 100.0 / total;
    }

    public static String grade(double percentage) {
        return percentage >= 80 ? "A" : percentage >= 60 ? "B" : "C";
    }
}
