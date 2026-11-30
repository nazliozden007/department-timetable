import java.util.ArrayList;
import java.util.List;

public class Timetable {
    private List<Assignment> assignments;

    public Timetable() {
        this.assignments = new ArrayList<>();
    }

    public List<Assignment> getAssignments() {
        return assignments;
    }

    public boolean isRoomFree(Room room, TimeSlot slot) {
        if (room == null || slot == null) {
            return false;
        }
        for (Assignment a : assignments) {
            if (a.getRoom().getId().equalsIgnoreCase(room.getId())
                    && a.getTimeSlot().overlapsWith(slot)) {
                return false;
            }
        }
        return true;
    }

    public boolean isSlotFree(TimeSlot slot, Room room) {
        return isRoomFree(room, slot);
    }

    public boolean isInstructorFree(String instructorId, TimeSlot slot) {
        if (instructorId == null || instructorId.isEmpty() || slot == null) {
            return true;
        }
        for (Assignment a : assignments) {
            if (instructorId.equalsIgnoreCase(a.getSession().getInstructorId())
                    && a.getTimeSlot().overlapsWith(slot)) {
                return false;
            }
        }
        return true;
    }

    public boolean isYearGroupFree(int year, TimeSlot slot) {
        if (slot == null) {
            return false;
        }
        for (Assignment a : assignments) {
            if (a.getSession().getYear() == year && a.getTimeSlot().overlapsWith(slot)) {
                return false;
            }
        }
        return true;
    }

    public boolean assign(Session session, TimeSlot slot, Room room) {
        if (session == null || slot == null || room == null) {
            return false;
        }
        if (!slot.isValidWorkingHours() || !room.isSuitableFor(session)) {
            return false;
        }
        if (!room.isAvailable(slot) || !isRoomFree(room, slot)
                || !isYearGroupFree(session.getYear(), slot)
                || !isInstructorFree(session.getInstructorId(), slot)) {
            return false;
        }
        assignments.add(new Assignment(session, slot, room));
        return true;
    }

    public boolean remove(Session session) {
        if (session == null) {
            return false;
        }
        return assignments.removeIf(a -> a.getSession().equals(session)
                || a.getSession().getName().equalsIgnoreCase(session.getName()));
    }

    public boolean modifyAssignment(Session session, TimeSlot newSlot, Room newRoom) {
        if (!remove(session)) {
            return false;
        }
        if (!assign(session, newSlot, newRoom)) {
            return false;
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
