import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Scheduler {
    private List<Course> courses;
    private List<Instructor> instructors;
    private List<Room> rooms;
    private List<String> constraints;
    private List<Session> unscheduledSessions;
    private Map<String, String> unscheduledReasons;
    private List<String> softWarnings;
    private Timetable timetable;

    public Scheduler() {
        this.courses = new ArrayList<>();
        this.instructors = new ArrayList<>();
        this.rooms = new ArrayList<>();
        this.constraints = new ArrayList<>();
        this.unscheduledSessions = new ArrayList<>();
        this.unscheduledReasons = new HashMap<>();
        this.softWarnings = new ArrayList<>();
        this.timetable = new Timetable();
    }

    public void setData(List<Course> courses, List<Instructor> instructors, List<Room> rooms) {
        this.courses = courses != null ? courses : new ArrayList<>();
        this.instructors = instructors != null ? instructors : new ArrayList<>();
        this.rooms = rooms != null ? rooms : new ArrayList<>();
    }

    public void setConstraints(List<String> constraints) {
        this.constraints = constraints != null ? constraints : new ArrayList<>();
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public Timetable getTimetable() {
        return timetable;
    }

    public List<String> getSoftWarnings() {
        return softWarnings;
    }

    public String getUnscheduledReason(Session session) {
        return unscheduledReasons.getOrDefault(session.getName(), "No suitable slot or room found");
    }

    public void loadData() {}

    public void generateTimetable() {
        this.timetable = new Timetable();
        this.unscheduledSessions = new ArrayList<>();
        this.unscheduledReasons = new HashMap<>();
        this.softWarnings = new ArrayList<>();

        Map<String, String> courseInstructorMap = new HashMap<>();
        Set<String> validCourseCodes = new HashSet<>();
        List<Session> allSessions = new ArrayList<>();

        for (Course c : courses) {
            validCourseCodes.add(c.getCode());
            courseInstructorMap.put(c.getCode(), c.getInstructorId());
            allSessions.addAll(c.createSessions());
        }

        Map<String, TimeSlot> fixedSlotsByCourse = new HashMap<>();
        Map<String, String> requiredRoomByCourse = new HashMap<>();
        Map<String, List<TimeSlot>> unavailableByCourse = new HashMap<>();

        for (String raw : constraints) {
            String[] p = raw.split("\\|");
            String type = p[0].trim();
            String courseCode = p[1].trim();

            if (!validCourseCodes.contains(courseCode)) {
                softWarnings.add("Constraint ignored: unknown course '" + courseCode + "' in rule: " + raw);
                continue;
            }

            if (type.equalsIgnoreCase("FIXED_TIME") && p.length >= 5) {
                String day = p[2].trim();
                int start = parseHour(p[3].trim());
                int end = parseHour(p[4].trim());
                if (start >= 9 && end <= 17 && end > start) {
                    fixedSlotsByCourse.put(courseCode, new TimeSlot(day, start, end));
                } else {
                    softWarnings.add("Invalid FIXED_TIME hours in rule: " + raw);
                }
            } else if (type.equalsIgnoreCase("ROOM_REQ") && p.length >= 3) {
                requiredRoomByCourse.put(courseCode, p[2].trim());
            } else if (type.equalsIgnoreCase("INSTRUCTOR_UNAVAIL") && p.length >= 5) {
                String day = p[2].trim();
                int start = parseHour(p[3].trim());
                int end = parseHour(p[4].trim());
                if (start >= 9 && end <= 17 && end > start) {
                    unavailableByCourse
                            .computeIfAbsent(courseCode, k -> new ArrayList<>())
                            .add(new TimeSlot(day, start, end));
                }
            }
        }

        List<TimeSlot> candidateSlots = buildCandidateSlots();
        Map<String, List<TimeSlot>> instructorBusySlots = new HashMap<>();
        Set<String> scheduledSessionNames = new HashSet<>();

        scheduleFixedRequests(allSessions, fixedSlotsByCourse, requiredRoomByCourse, unavailableByCourse,
                courseInstructorMap, instructorBusySlots, scheduledSessionNames);

        scheduleRemainingSessions(allSessions, candidateSlots, fixedSlotsByCourse, requiredRoomByCourse,
                unavailableByCourse, courseInstructorMap, instructorBusySlots, scheduledSessionNames);
    }

    private void scheduleFixedRequests(
            List<Session> allSessions,
            Map<String, TimeSlot> fixedSlotsByCourse,
            Map<String, String> requiredRoomByCourse,
            Map<String, List<TimeSlot>> unavailableByCourse,
            Map<String, String> courseInstructorMap,
            Map<String, List<TimeSlot>> instructorBusySlots,
            Set<String> scheduledSessionNames) {

        for (Session session : allSessions) {
            TimeSlot fixedSlot = fixedSlotsByCourse.get(session.getCourseCode());
            if (fixedSlot == null) {
                continue;
            }

            String instId = courseInstructorMap.get(session.getCourseCode());
            if (isUnavailableForCourse(unavailableByCourse, session.getCourseCode(), fixedSlot)) {
                unscheduledSessions.add(session);
                unscheduledReasons.put(session.getName(), "Fixed time " + fixedSlot + " conflicts with instructor unavailability (HC-07)");
                scheduledSessionNames.add(session.getName());
                continue;
            }

            if (isInstructorBusy(instructorBusySlots, instId, fixedSlot)) {
                unscheduledSessions.add(session);
                unscheduledReasons.put(session.getName(), "Fixed time " + fixedSlot + " conflicts with instructor schedule (HC-01)");
                scheduledSessionNames.add(session.getName());
                continue;
            }

            List<Room> orderedRooms = orderRoomsForSession(session, requiredRoomByCourse.get(session.getCourseCode()));
            boolean placed = false;
            for (Room room : orderedRooms) {
                if (timetable.assign(session, fixedSlot, room)) {
                    markInstructorBusy(instructorBusySlots, instId, fixedSlot);
                    evaluateSoftConstraints(session, fixedSlot);
                    scheduledSessionNames.add(session.getName());
                    placed = true;
                    break;
                }
            }

            if (!placed) {
                unscheduledSessions.add(session);
                unscheduledReasons.put(session.getName(), "No suitable room available for fixed time " + fixedSlot + " (HC-02 / HC-05 / HC-06)");
                scheduledSessionNames.add(session.getName());
            }
        }
    }

    private void scheduleRemainingSessions(
            List<Session> allSessions,
            List<TimeSlot> candidateSlots,
            Map<String, TimeSlot> fixedSlotsByCourse,
            Map<String, String> requiredRoomByCourse,
            Map<String, List<TimeSlot>> unavailableByCourse,
            Map<String, String> courseInstructorMap,
            Map<String, List<TimeSlot>> instructorBusySlots,
            Set<String> scheduledSessionNames) {

        for (Session session : allSessions) {
            if (scheduledSessionNames.contains(session.getName())) {
                continue;
            }

            boolean placed = false;
            String failReason = "No valid slot/room combination found";
            String instId = courseInstructorMap.get(session.getCourseCode());
            List<Room> orderedRooms = orderRoomsForSession(session, requiredRoomByCourse.get(session.getCourseCode()));

            boolean hasAnyCapacityAndTypeRoom = false;
            for (Room r : orderedRooms) {
                if (r.getCapacity() >= session.getExpectedStudents()
                        && r.getType().equalsIgnoreCase(session.getRequiredRoomType())) {
                    hasAnyCapacityAndTypeRoom = true;
                    break;
                }
            }

            if (!hasAnyCapacityAndTypeRoom) {
                failReason = "NO ROOM: no " + session.getRequiredRoomType() + " with capacity >= " + session.getExpectedStudents() + " (HC-05)";
            }

            for (TimeSlot slot : candidateSlots) {
                if (slot.getEndHour() - slot.getStartHour() != session.getHours()) {
                    continue;
                }
                if (isUnavailableForCourse(unavailableByCourse, session.getCourseCode(), slot)) {
                    continue;
                }
                if (isInstructorBusy(instructorBusySlots, instId, slot)) {
                    continue;
                }
                for (Room room : orderedRooms) {
                    if (timetable.assign(session, slot, room)) {
                        markInstructorBusy(instructorBusySlots, instId, slot);
                        evaluateSoftConstraints(session, slot);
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
                unscheduledReasons.put(session.getName(), failReason);
            }
        }
    }

    public void evaluateSoftConstraints(Session session, TimeSlot slot) {
        if (slot.getStartHour() >= 13) {
            softWarnings.add("SC-02/SC-03 check: " + session.getName() + " scheduled in afternoon (" + slot + ")");
        }
    }

    private List<Room> orderRoomsForSession(Session session, String preferredRoomId) {
        List<Room> ordered = new ArrayList<>();
        if (preferredRoomId != null && !preferredRoomId.isEmpty()) {
            for (Room r : rooms) {
                if (r.getId().equalsIgnoreCase(preferredRoomId)) {
                    ordered.add(r);
                }
            }
        }
        for (Room r : rooms) {
            if (!ordered.contains(r)) {
                ordered.add(r);
            }
        }
        return ordered;
    }

    private boolean isUnavailableForCourse(Map<String, List<TimeSlot>> unavailMap, String courseCode, TimeSlot slot) {
        List<TimeSlot> list = unavailMap.get(courseCode);
        if (list == null) {
            return false;
        }
        for (TimeSlot blocked : list) {
            if (blocked.getDay().equalsIgnoreCase(slot.getDay()) && blocked.overlapsWith(slot)) {
                return true;
            }
        }
        return false;
    }

    private int parseHour(String hhmm) {
        try {
            String clean = hhmm.trim();
            if (clean.contains(":")) {
                clean = clean.substring(0, clean.indexOf(":"));
            }
            return Integer.parseInt(clean);
        } catch (NumberFormatException e) {
            return -1;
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

    public void printUnscheduledReport() {
        if (unscheduledSessions.isEmpty()) {
            System.out.println("All sessions scheduled successfully.");
            return;
        }
        System.out.println("Unscheduled sessions:");
        for (Session s : unscheduledSessions) {
            System.out.println("- " + s.getName() + " (Year " + s.getYear() + ", " + s.getHours() + "h, " + s.getRequiredRoomType() + ") -> " + getUnscheduledReason(s));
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
                    .append(" | Students: ").append(s.getExpectedStudents())
                    .append(" | Reason: ").append(getUnscheduledReason(s)).append("\n");
        }
        sb.append("\nPlease assist with allocating suitable rooms.\n\nBest regards,\nDepartment Timetable System");
        return sb.toString();
    }

    public List<Session> getUnscheduled() {
        return unscheduledSessions;
    }
}