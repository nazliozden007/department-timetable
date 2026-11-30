import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class ReportGenerator {
    public void generateTimetableReport(Timetable timetable, String filePath) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            pw.println("DEPARTMENT COURSE TIMETABLE REPORT");
            pw.println("==================================================");
            List<Assignment> assignments = timetable.getAssignments();
            if (assignments.isEmpty()) {
                pw.println("No scheduled sessions.");
            } else {
                for (Assignment a : assignments) {
                    pw.println(a.getSession().getName()
                            + " (Year " + a.getSession().getYear() + ")"
                            + " | " + a.getTimeSlot()
                            + " | Room: " + a.getRoom().getId()
                            + " (" + a.getRoom().getType() + ")");
                }
            }
        } catch (IOException e) {
            System.out.println("Failed to write timetable report to " + filePath + ": " + e.getMessage());
        }
    }

    public void generateWarningsReport(List<String> warnings, String filePath) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            pw.println("WARNINGS AND UNSCHEDULED REPORT");
            pw.println("==================================================");
            if (warnings == null || warnings.isEmpty()) {
                pw.println("No warnings.");
            } else {
                for (String w : warnings) {
                    pw.println("- " + w);
                }
            }
        } catch (IOException e) {
            System.out.println("Failed to write warnings report to " + filePath + ": " + e.getMessage());
        }
    }
}
