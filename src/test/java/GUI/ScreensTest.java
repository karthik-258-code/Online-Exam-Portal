package GUI;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import Database.TestDb;
import Student.AttemptExam;
import Student.StudentDashboard;
import Student.StudentResults;
import Teacher.CreateExam;
import Teacher.TeacherDashboard;
import Teacher.TeacherResults;
import Teacher.UploadPDF;
import java.awt.GraphicsEnvironment;
import java.util.List;
import java.util.concurrent.*;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.*;
import org.junit.jupiter.api.*;

/** Opens the real windows, so it is skipped on machines without a display. */
class ScreensTest {

    @BeforeAll
    static void startJavaFx() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        CountDownLatch ready = new CountDownLatch(1);
        Platform.startup(ready::countDown);
        assertTrue(ready.await(20, TimeUnit.SECONDS));
        Platform.setImplicitExit(false);
    }

    @BeforeEach
    void setUp() throws Exception {
        TestDb.reset();
        TestDb.update("INSERT INTO EXAM (exam_id, teacher_id, exam_title) VALUES (1, 1, 'Maths')");
        for (int i = 1; i <= 3; i++) {
            TestDb.update("INSERT INTO EXAM_QUESTION VALUES (" + i + ", 1, 'Q" + i + "', 'a', 'b', 'c', 'd', '"
                    + "ABC".charAt(i - 1) + "')");
        }
    }

    @AfterEach
    void closeWindows() throws Exception {
        onFx(() -> List.copyOf(Window.getWindows()).forEach(Window::hide));
    }

    @Test
    void everyScreenOpens() throws Exception {
        onFx(() -> {
            LoginScreen.show(new Stage());
            AdminDashboard.show(1);
            ViewStudents.show();
            ViewTeachers.show();
            ViewResults.show();
            StudentDashboard.show(1);
            StudentResults.show(1);
            TeacherDashboard.show(1);
            TeacherResults.show(1);
            CreateExam.show(1, () -> { });
            UploadPDF.show(1, () -> { });
            AttemptExam.show(1, 1, () -> { });
            assertEquals(12, Window.getWindows().size());
        });
    }

    @Test
    void examKeepsAnswersWhileMovingAndScoresThem() throws Exception {
        onFx(() -> {
            AttemptExam.show(1, 1, () -> { });
            select("#optA");      // Q1 correct
            press("Next");
            select("#optD");      // Q2 wrong
            press("Next");
            select("#optC");      // Q3 correct
            press("Previous");
            assertTrue(((RadioButton) find("#optD")).isSelected());
            press("Submit Exam");
        });
        assertEquals("2", TestDb.value("SELECT correct_answers FROM RESULT"));
        assertEquals("N", TestDb.value("SELECT auto_submitted FROM STUDENT_EXAM"));
    }

    @Test
    void examSubmitsItselfWhenTimeRunsOut() throws Exception {
        TestDb.update("UPDATE EXAM SET start_time = LOCALTIMESTAMP, end_time = DATEADD(SECOND, 3, LOCALTIMESTAMP)");
        onFx(() -> {
            AttemptExam.show(1, 1, () -> { });
            select("#optA");
        });
        for (int i = 0; i < 80 && TestDb.value("SELECT 1 FROM RESULT") == null; i++) {
            Thread.sleep(100);
        }
        assertEquals("1", TestDb.value("SELECT correct_answers FROM RESULT"));
        assertEquals("Y", TestDb.value("SELECT auto_submitted FROM STUDENT_EXAM"));
    }

    @Test
    void logoutReturnsToLogin() throws Exception {
        onFx(() -> {
            AdminDashboard.show(1);
            ViewStudents.show();
            ((Button) Window.getWindows().get(0).getScene().lookup("#logoutBtn")).fire();
            assertEquals(1, Window.getWindows().size());
            assertEquals("Online Exam Portal - Login", ((Stage) Window.getWindows().get(0)).getTitle());
        });
    }

    @Test
    void loginChecksPasswordAndRole() throws Exception {
        assertArrayEquals(new String[]{"Student", "1"}, LoginScreen.authenticateUser("karthik", "stud123"));
        assertArrayEquals(new String[]{"Student", "2"}, LoginScreen.authenticateUser("meena", "stud234"));
        assertArrayEquals(new String[]{"Teacher", "1"}, LoginScreen.authenticateUser("ravi", "teach101"));
        assertArrayEquals(new String[]{"Teacher", "2"}, LoginScreen.authenticateUser("sita", "teach102"));
        assertArrayEquals(new String[]{"Admin", "1"}, LoginScreen.authenticateUser("admin", "admin123"));
        assertNull(LoginScreen.authenticateUser("admin", "wrong"));
    }

    private static Node find(String selector) {
        return Window.getWindows().get(0).getScene().lookup(selector);
    }

    private static void select(String selector) {
        ((RadioButton) find(selector)).fire();
    }

    private static void press(String text) {
        Window.getWindows().get(0).getScene().getRoot().lookupAll(".button").stream()
                .map(Button.class::cast).filter(b -> b.getText().equals(text)).findFirst().orElseThrow().fire();
    }

    private static void onFx(Runnable action) throws Exception {
        FutureTask<Void> task = new FutureTask<>(action, null);
        Platform.runLater(task);
        task.get(30, TimeUnit.SECONDS);
    }
}
