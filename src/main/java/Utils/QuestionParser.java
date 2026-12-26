package Utils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads questions out of plain text in this format:
 *
 * <pre>
 * 1. Question text
 * A) ... B) ... C) ... D) ...
 * Answer: B
 * </pre>
 *
 * A question that does not fit the format is an error, never a guess: a wrong
 * answer key would silently mis-grade every student.
 */
public final class QuestionParser {

    // A number only starts a question at the beginning of a line and before a space,
    // so decimals such as 3.14 are left alone.
    private static final Pattern QUESTION_START = Pattern.compile("(?m)^\\s*(\\d+)\\.\\s");

    private static final Pattern QUESTION = Pattern.compile(
            "^(.+?)" + option("A") + option("B") + option("C") + option("D")
                    + "\\b(?i:answer)\\s*[:\\-]?\\s*\\(?([A-Da-d])\\b(.*)$");

    private static final Pattern OPTION_A = Pattern.compile("(?<!\\w)A\\)");

    private QuestionParser() {
    }

    private static String option(String letter) {
        return "(?<!\\w)\\(?" + letter + "\\)(.+?)";
    }

    public static List<Question> parse(String rawText) {
        String text = rawText.replace("\r", "").replace('\u00A0', ' ');
        List<Question> questions = new ArrayList<>();

        Matcher start = QUESTION_START.matcher(text);
        boolean found = start.find();
        while (found) {
            String number = start.group(1);
            int from = start.end();
            found = start.find();
            int to = found ? start.start() : text.length();
            questions.add(parseOne(number, text.substring(from, to)));
        }

        if (questions.isEmpty()) {
            throw new IllegalArgumentException("No questions found. Start each question on a new line, like \"1. ...\"");
        }
        return questions;
    }

    private static Question parseOne(String number, String block) {
        Matcher m = QUESTION.matcher(block.replaceAll("\\s+", " ").trim());
        // A second "A)" after the answer means two questions ran together.
        if (!m.matches() || OPTION_A.matcher(m.group(7)).find()) {
            throw new IllegalArgumentException(
                    "Question " + number + " needs options A) to D) and a line like \"Answer: B\"");
        }
        String[] parts = new String[5];
        for (int i = 0; i < parts.length; i++) {
            parts[i] = m.group(i + 1).trim();
            if (parts[i].isEmpty()) {
                throw new IllegalArgumentException("Question " + number + " has an empty question or option");
            }
        }
        return new Question(parts[0], parts[1], parts[2], parts[3], parts[4], m.group(6).toUpperCase());
    }
}
