import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Stores the assignments. The scheduling rules themselves are checked by Scheduler. */
public class Timetable {
    private List<Assignment> assignments = new ArrayList<>();

    public List<Assignment> getAssignments() {
        return assignments;
    }

    public void add(Assignment assignment) {
        assignments.add(assignment);
        assignments.sort(Comparator
                .comparingInt((Assignment a) -> a.getTimeSlot().getDayIndex())
                .thenComparingInt(a -> a.getTimeSlot().getStartHour()));
    }

    public void remove(Assignment assignment) {
        assignments.remove(assignment);
    }

    public Assignment find(String sessionName) {
        for (Assignment a : assignments) {
            if (a.getSession().getName().equalsIgnoreCase(sessionName)) {
                return a;
            }
        }
        return null;
    }

    public boolean isRoomFree(Room room, TimeSlot slot) {
        for (Assignment a : assignments) {
            if (a.getRoom().getId().equalsIgnoreCase(room.getId())
                    && a.getTimeSlot().overlapsWith(slot)) {
                return false;
            }
        }
        return true;
    }

    public boolean isInstructorFree(String instructorId, TimeSlot slot) {
        for (Assignment a : assignments) {
            if (a.getSession().getInstructorId().equalsIgnoreCase(instructorId)
                    && a.getTimeSlot().overlapsWith(slot)) {
                return false;
            }
        }
        return true;
    }

    public boolean isYearGroupFree(int year, TimeSlot slot) {
        for (Assignment a : assignments) {
            if (a.getSession().getYear() == year && a.getTimeSlot().overlapsWith(slot)) {
                return false;
            }
        }
        return true;
    }

    public List<Assignment> getTimetableForYear(int year) {
        List<Assignment> result = new ArrayList<>();
        for (Assignment a : assignments) {
            if (a.getSession().getYear() == year) {
                result.add(a);
            }
        }
        return result;
    }
}
