import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/** Formats timetables and reports, and writes text files. */
public class ReportGenerator {
    private final Scheduler scheduler;

    public ReportGenerator(Scheduler scheduler) {
        this.scheduler = scheduler;
    }

    public String formatAssignment(Assignment a) {
        Session s = a.getSession();
        return String.format("%-10s | %-32s | Year %d | %-12s | %-21s | %s (%s)",
                s.getName(), scheduler.getCourseTitle(s.getCourseCode()), s.getYear(),
                scheduler.getInstructorName(s.getInstructorId()), a.getTimeSlot(),
                a.getRoom().getId(), a.getRoom().getType());
    }

    public String formatProblems() {
        StringBuilder sb = new StringBuilder();
        if (scheduler.getUnscheduled().isEmpty()) {
            sb.append("All sessions are scheduled.\n");
        } else {
            sb.append("Unscheduled sessions:\n");
            scheduler.getUnscheduled().forEach((s, reason) -> sb.append("- ").append(s.getName())
                    .append(" (Year ").append(s.getYear()).append(", ").append(s.getHours())
                    .append(" h, ").append(s.getExpectedStudents()).append(" students) -> ")
                    .append(reason).append("\n"));
        }
        List<String> warnings = scheduler.getSoftWarnings();
        if (warnings.isEmpty()) {
            sb.append("No soft-constraint warnings.\n");
        } else {
            sb.append("Soft-constraint warnings:\n");
            warnings.forEach(w -> sb.append("- ").append(w).append("\n"));
        }
        return sb.toString();
    }

    /** Full report: one section per year group, then problems. */
    public String buildTimetableReport() {
        StringBuilder sb = new StringBuilder("DEPARTMENT COURSE TIMETABLE REPORT\n");
        for (int year = 1; year <= 4; year++) {
            sb.append("\n=== YEAR ").append(year).append(" ===\n");
            List<Assignment> list = scheduler.getTimetable().getTimetableForYear(year);
            if (list.isEmpty()) {
                sb.append("No scheduled sessions.\n");
            }
            list.forEach(a -> sb.append(formatAssignment(a)).append("\n"));
        }
        return sb.append("\n").append(formatProblems()).toString();
    }

    public boolean save(String text, String path) {
        File parent = new File(path).getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            pw.print(text);
            return true;
        } catch (IOException e) {
            System.out.println("Could not write " + path + ": " + e.getMessage());
            return false;
        }
    }
}
