import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Scheduler {
    private List<Course> courses;
    private List<Instructor> instructors;
    private List<Room> rooms;
    private List<Session> unscheduledSessions;
    private Timetable timetable;

    public Scheduler() {
        this.courses = new ArrayList<>();
        this.instructors = new ArrayList<>();
        this.rooms = new ArrayList<>();
        this.unscheduledSessions = new ArrayList<>();
        this.timetable = new Timetable();
    }

    public void setData(List<Course> courses, List<Instructor> instructors, List<Room> rooms) {
        this.courses = courses != null ? courses : new ArrayList<>();
        this.instructors = instructors != null ? instructors : new ArrayList<>();
        this.rooms = rooms != null ? rooms : new ArrayList<>();
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public Timetable getTimetable() {
        return timetable;
    }

    public void loadData() {}

    public void generateTimetable() {
        this.timetable = new Timetable();
        this.unscheduledSessions = new ArrayList<>();

        Map<String, String> courseInstructorMap = new HashMap<>();
        List<Session> allSessions = new ArrayList<>();
        for (Course c : courses) {
            courseInstructorMap.put(c.getCode(), c.getInstructorId());
            allSessions.addAll(c.createSessions());
        }

        List<TimeSlot> candidateSlots = buildCandidateSlots();
        Map<String, List<TimeSlot>> instructorBusySlots = new HashMap<>();

        for (Session session : allSessions) {
            boolean placed = false;
            String instId = courseInstructorMap.get(session.getCourseCode());

            for (TimeSlot slot : candidateSlots) {
                if (slot.getEndHour() - slot.getStartHour() != session.getHours() && session.getHours() > 4) {
                    continue;
                }
                if (isInstructorBusy(instructorBusySlots, instId, slot)) {
                    continue;
                }
                for (Room room : rooms) {
                    if (timetable.assign(session, slot, room)) {
                        markInstructorBusy(instructorBusySlots, instId, slot);
                        placed = true;
                        break;
                    }
                }
                if (placed) {
                    break;
                }
            }

            if (!placed) {
                unscheduledSessions.add(session);
            }
        }
    }

    private List<TimeSlot> buildCandidateSlots() {
        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
        List<TimeSlot> slots = new ArrayList<>();
        int[] durations = {1, 2, 3, 4};
        for (String day : days) {
            for (int dur : durations) {
                for (int start = 9; start + dur <= 17; start++) {
                    slots.add(new TimeSlot(day, start, start + dur));
                }
            }
        }
        return slots;
    }

    private boolean isInstructorBusy(Map<String, List<TimeSlot>> busyMap, String instId, TimeSlot slot) {
        if (instId == null || instId.isEmpty()) {
            return false;
        }
        List<TimeSlot> list = busyMap.get(instId);
        if (list == null) {
            return false;
        }
        for (TimeSlot busy : list) {
            if (busy.overlapsWith(slot)) {
                return true;
            }
        }
        return false;
    }

    private void markInstructorBusy(Map<String, List<TimeSlot>> busyMap, String instId, TimeSlot slot) {
        if (instId == null || instId.isEmpty()) {
            return;
        }
        busyMap.computeIfAbsent(instId, k -> new ArrayList<>()).add(slot);
    }

    public void scheduleFixedRequests() {}
    public void scheduleRemainingSessions() {}
    public void evaluateSoftConstraints(Session session, TimeSlot slot) {}

    public void printUnscheduledReport() {
        if (unscheduledSessions.isEmpty()) {
            System.out.println("All sessions scheduled successfully.");
            return;
        }
        System.out.println("Unscheduled sessions:");
        for (Session s : unscheduledSessions) {
            System.out.println("- " + s.getName() + " (Year " + s.getYear() + ", " + s.getHours() + "h, " + s.getRequiredRoomType() + ")");
        }
    }

    public String generateClassroomRequestEmail() {
        if (unscheduledSessions.isEmpty()) {
            return "No unscheduled sessions found. Classroom request email is not needed.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Subject: Classroom / Lab Allocation Request - Software Engineering Department\n\n");
        sb.append("Dear Administration,\n\n");
        sb.append("The following sessions could not be scheduled due to room availability or capacity constraints:\n");
        for (Session s : unscheduledSessions) {
            sb.append("- Course Session: ").append(s.getName())
              .append(" | Year: ").append(s.getYear())
              .append(" | Hours: ").append(s.getHours())
              .append(" | Required Room Type: ").append(s.getRequiredRoomType())
              .append(" | Students: ").append(s.getExpectedStudents()).append("\n");
        }
        sb.append("\nPlease assist with allocating suitable rooms.\n\nBest regards,\nDepartment Timetable System");
        return sb.toString();
    }

    public List<Session> getUnscheduled() {
        return unscheduledSessions;
    }
}
