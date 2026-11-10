import java.util.ArrayList;
import java.util.List;

public class Timetable {
    private List<Assignment> assignments;

    public Timetable() {
        this.assignments = new ArrayList<>();
    }

    public boolean assign(Session session, TimeSlot slot, Room room) {
        return false;
    }

    public boolean remove(Session session) {
        return false;
    }

    public boolean isSlotFree(TimeSlot slot, Room room) {
        return true;
    }

    public boolean isInstructorFree(String instructorId, TimeSlot slot) {
        return true;
    }

    public boolean isRoomFree(Room room, TimeSlot slot) {
        return true;
    }

    public boolean isYearGroupFree(int year, TimeSlot slot) {
        return true;
    }

    public boolean modifyAssignment(Session session, TimeSlot newSlot, Room newRoom) {
        return false;
    }

    public List<Assignment> getTimetableForYear(int year) {
        return new ArrayList<>();
    }
}