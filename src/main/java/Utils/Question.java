package Utils;

/** One multiple-choice question. {@code correct} is A, B, C or D. */
public record Question(String text, String a, String b, String c, String d, String correct) {
}
