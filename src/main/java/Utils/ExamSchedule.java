package Utils;

import java.time.LocalDateTime;

/** When an exam may be taken. Exams made from "Upload Questions PDF" have no times and are always open. */
public record ExamSchedule(LocalDateTime start, LocalDateTime end) {

    public String status(LocalDateTime now) {
        if (start != null && now.isBefore(start)) return "Scheduled";
        if (end != null && !now.isBefore(end)) return "Completed";
        return "Ongoing";
    }

    public boolean isOpen(LocalDateTime now) {
        return status(now).equals("Ongoing");
    }
}
