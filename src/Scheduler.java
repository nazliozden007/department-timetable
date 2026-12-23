import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Builds the timetable and checks every hard and soft constraint. */
public class Scheduler {
    private List<Course> courses = new ArrayList<>();
    private List<Instructor> instructors = new ArrayList<>();
    private List<Room> rooms = new ArrayList<>();

    // Special requests, keyed by course code
    private final Map<String, TimeSlot> fixedSlots = new HashMap<>();
    private final Map<String, Room> mandatoryRooms = new HashMap<>();
    private final Map<String, Room> preferredRooms = new HashMap<>();
    private final Set<String> labBeforeTheoryAllowed = new LinkedHashSet<>();

    private Timetable timetable = new Timetable();
    private final Map<Session, String> unscheduled = new LinkedHashMap<>();
    private final Set<Session> noRoomSessions = new LinkedHashSet<>();

    public void setData(List<Course> courses, List<Instructor> instructors, List<Room> rooms) {
        this.courses = courses;
        this.instructors = instructors;
        this.rooms = rooms;
        timetable = new Timetable();
        unscheduled.clear();
        noRoomSessions.clear();
    }

    /** The lines were already validated by DataLoader. Call after setData. */
    public void setConstraints(List<String> constraints) {
        fixedSlots.clear();
        mandatoryRooms.clear();
        preferredRooms.clear();
        labBeforeTheoryAllowed.clear();
        for (String line : constraints) {
            String[] p = line.split("\\|");
            for (int i = 0; i < p.length; i++) {
                p[i] = p[i].trim();
            }
            String type = p[0].toUpperCase();
            String course = p[1];
            switch (type) {
                case "FIXED_TIME" -> fixedSlots.put(course,
                        new TimeSlot(p[2], TimeSlot.parseHour(p[3]), TimeSlot.parseHour(p[4])));
                case "ROOM_REQ" -> {
                    boolean preferred = p.length > 3 && p[3].equalsIgnoreCase("PREFERRED");
                    (preferred ? preferredRooms : mandatoryRooms).put(course, findRoom(p[2]));
                }
                case "INSTRUCTOR_UNAVAIL" -> {
                    Instructor instructor = findInstructor(instructorOf(course));
                    if (instructor != null) {
                        instructor.addUnavailableSlot(
                                new TimeSlot(p[2], TimeSlot.parseHour(p[3]), TimeSlot.parseHour(p[4])));
                    }
                }
                case "LAB_BEFORE_THEORY" -> labBeforeTheoryAllowed.add(course);
                default -> { }
            }
        }
    }

    // ------------------------------------------------------------ generation

    public void generateTimetable() {
        timetable = new Timetable();
        unscheduled.clear();
        noRoomSessions.clear();

        List<Session> fixed = new ArrayList<>();
        List<Session> flexible = new ArrayList<>();
        for (Course c : courses) {
            for (Session s : c.createSessions()) {
                (fixedSlotFor(s) != null ? fixed : flexible).add(s);
            }
        }
        scheduleFixedRequests(fixed);
        scheduleRemainingSessions(flexible);
    }

    private void scheduleFixedRequests(List<Session> sessions) {
        for (Session s : sessions) {
            TimeSlot slot = fixedSlotFor(s);
            if (slot.getEndHour() - slot.getStartHour() != s.getHours()) {
                unscheduled.put(s, "Fixed time " + slot + " does not match the block length of "
                        + s.getHours() + " h (HC-08)");
                continue;
            }
            Set<String> violations = new LinkedHashSet<>();
            boolean placed = false;
            for (Room room : orderedRooms(s)) {
                String violation = checkHardConstraints(s, slot, room);
                if (violation == null) {
                    timetable.add(new Assignment(s, slot, room));
                    placed = true;
                    break;
                }
                violations.add(violation);
            }
            if (!placed) {
                recordFailure(s, "Fixed time " + slot, violations);
            }
        }
    }

    private void scheduleRemainingSessions(List<Session> sessions) {
        for (Session s : sessions) {
            Set<String> violations = new LinkedHashSet<>();
            Assignment best = null;
            int bestPenalty = Integer.MAX_VALUE;
            // Try day by day, hour by hour, room by room. Keep the first valid
            // candidate with the fewest soft-constraint violations.
            for (String day : TimeSlot.DAYS) {
                for (int start = 9; start + s.getHours() <= 17; start++) {
                    TimeSlot slot = new TimeSlot(day, start, start + s.getHours());
                    for (Room room : orderedRooms(s)) {
                        String violation = checkHardConstraints(s, slot, room);
                        if (violation != null) {
                            violations.add(violation);
                            continue;
                        }
                        int penalty = checkSoftConstraints(s, slot).size();
                        if (penalty < bestPenalty) {
                            best = new Assignment(s, slot, room);
                            bestPenalty = penalty;
                        }
                    }
                }
            }
            if (best != null) {
                timetable.add(best);
            } else {
                recordFailure(s, "No valid slot", violations);
            }
        }
    }

    /** Separates a room shortage (leads to a classroom request) from other problems. */
    private void recordFailure(Session s, String context, Set<String> violations) {
        boolean suitableRoomExists = false;
        for (Room r : orderedRooms(s)) {
            suitableRoomExists |= r.isSuitableFor(s);
        }
        if (!suitableRoomExists) {
            noRoomSessions.add(s);
            unscheduled.put(s, "NO ROOM: no " + s.getRequiredRoomType() + " with capacity >= "
                    + s.getExpectedStudents() + " (HC-05 / HC-06)");
            return;
        }
        // Capacity/type messages only describe the unsuitable rooms, so leave them out.
        List<String> codes = new ArrayList<>();
        for (String v : violations) {
            String code = v.substring(0, 5);
            if (!code.equals("HC-05") && !code.equals("HC-06") && !codes.contains(code)) {
                codes.add(code);
            }
        }
        unscheduled.put(s, "CONSTRAINT: " + context + " rejected by " + String.join(", ", codes));
    }

    // ------------------------------------------------------------ constraints

    /** Returns null if the placement is allowed, otherwise the first violated hard constraint. */
    public String checkHardConstraints(Session s, TimeSlot slot, Room room) {
        if (!slot.isValidWorkingHours()) {
            return "HC-04: session is outside working hours (Mon-Fri, 09:00-17:00)";
        }
        TimeSlot fixed = fixedSlotFor(s);
        if (fixed != null && !fixed.toString().equals(slot.toString())) {
            return "HC-08: this session is fixed at " + fixed;
        }
        if (!room.matchesType(s)) {
            return "HC-06: session needs a " + s.getRequiredRoomType() + ", " + room.getId()
                    + " is a " + room.getType();
        }
        Room required = mandatoryRooms.get(s.getCourseCode());
        if (required != null && required.matchesType(s) && required != room) {
            return "HC-08: this course must use room " + required.getId();
        }
        if (!room.hasCapacityFor(s)) {
            return "HC-05: room capacity " + room.getCapacity() + " is below "
                    + s.getExpectedStudents() + " students";
        }
        if (!room.isAvailable(slot)) {
            return "HC-09: room " + room.getId() + " is unavailable at this time";
        }
        Instructor instructor = findInstructor(s.getInstructorId());
        if (instructor != null && !instructor.isAvailable(slot)) {
            return "HC-07: " + instructor.getName() + " is unavailable at this time";
        }
        if (!timetable.isRoomFree(room, slot)) {
            return "HC-02: room " + room.getId() + " is already occupied at this time";
        }
        if (!timetable.isInstructorFree(s.getInstructorId(), slot)) {
            return "HC-01: instructor is already teaching at this time";
        }
        if (!timetable.isYearGroupFree(s.getYear(), slot)) {
            return "HC-03: Year " + s.getYear() + " already has a session at this time";
        }
        return null;
    }

    /** Soft constraints for one session against the rest of the timetable. */
    public List<String> checkSoftConstraints(Session s, TimeSlot slot) {
        List<String> result = new ArrayList<>();

        Assignment other = timetable.find(s.getCourseCode() + (s.getKind() == 'L' ? "-T" : "-L"));
        if (other != null && !labBeforeTheoryAllowed.contains(s.getCourseCode())) {
            TimeSlot theory = s.getKind() == 'L' ? other.getTimeSlot() : slot;
            TimeSlot lab = s.getKind() == 'L' ? slot : other.getTimeSlot();
            if (isBefore(lab, theory)) {
                result.add("SC-01: laboratory is scheduled before theory");
            }
        }

        Instructor instructor = findInstructor(s.getInstructorId());
        if (instructor != null && !instructor.prefers(slot)) {
            result.add("SC-02: outside the preferred hours of " + instructor.getName());
        }

        if (createsGap(s, slot)) {
            result.add("SC-03: Year " + s.getYear() + " gets a gap on " + slot.getDay());
        }
        return result;
    }

    private boolean isBefore(TimeSlot a, TimeSlot b) {
        return a.getDayIndex() < b.getDayIndex()
                || (a.getDayIndex() == b.getDayIndex() && a.getStartHour() < b.getStartHour());
    }

    /** True if the year group has sessions that day and the new one touches none of them. */
    private boolean createsGap(Session s, TimeSlot slot) {
        boolean hasOthers = false;
        for (Assignment a : timetable.getTimetableForYear(s.getYear())) {
            TimeSlot t = a.getTimeSlot();
            if (a.getSession().getName().equals(s.getName()) || !t.getDay().equals(slot.getDay())) {
                continue;
            }
            hasOthers = true;
            if (t.getEndHour() == slot.getStartHour() || slot.getEndHour() == t.getStartHour()) {
                return false;
            }
        }
        return hasOthers;
    }

    /** Warnings for the timetable as it is now (also valid after manual changes). */
    public List<String> getSoftWarnings() {
        List<String> result = new ArrayList<>();
        for (Assignment a : timetable.getAssignments()) {
            for (String w : checkSoftConstraints(a.getSession(), a.getTimeSlot())) {
                result.add(a.getSession().getName() + " - " + w);
            }
        }
        return result;
    }

    // ------------------------------------------------------------ manual changes

    /** Checks a move as if the session had been taken out. The timetable is not changed. */
    public String checkMove(Assignment current, TimeSlot slot, Room room) {
        timetable.remove(current);
        String violation = checkHardConstraints(current.getSession(), slot, room);
        timetable.add(current);
        return violation;
    }

    /** Moves the session only if all hard constraints hold; otherwise nothing changes. */
    public String move(Assignment current, TimeSlot slot, Room room) {
        String violation = checkMove(current, slot, room);
        if (violation == null) {
            timetable.remove(current);
            timetable.add(new Assignment(current.getSession(), slot, room));
        }
        return violation;
    }

    public void removeAssignment(Assignment assignment) {
        timetable.remove(assignment);
        unscheduled.put(assignment.getSession(), "REMOVED: removed by the coordinator");
    }

    // ------------------------------------------------------------ classroom request

    /** First time at which both the year group and the instructor are free. */
    private TimeSlot suggestTime(Session s) {
        TimeSlot fixed = fixedSlotFor(s);
        if (fixed != null) {
            return fixed;
        }
        Instructor instructor = findInstructor(s.getInstructorId());
        for (String day : TimeSlot.DAYS) {
            for (int start = 9; start + s.getHours() <= 17; start++) {
                TimeSlot slot = new TimeSlot(day, start, start + s.getHours());
                if (timetable.isYearGroupFree(s.getYear(), slot)
                        && timetable.isInstructorFree(s.getInstructorId(), slot)
                        && (instructor == null || instructor.isAvailable(slot))) {
                    return slot;
                }
            }
        }
        return null;
    }

    public String generateClassroomRequestEmail(Session s) {
        TimeSlot slot = suggestTime(s);
        String title = getCourseTitle(s.getCourseCode());
        return "Subject: Classroom Request - " + s.getName() + "\n\n"
                + "Dear Student Affairs Office,\n\n"
                + "We are preparing the department course timetable for the upcoming semester.\n"
                + "A suitable room could not be assigned for the following session:\n\n"
                + "Course: " + s.getCourseCode() + " - " + title
                + (s.getKind() == 'L' ? " (Laboratory)" : " (Theory)") + "\n"
                + "Year group: " + s.getYear() + "\n"
                + "Number of students: " + s.getExpectedStudents() + "\n"
                + "Required room type: " + s.getRequiredRoomType() + "\n"
                + "Duration: " + s.getHours() + " h\n"
                + "Requested time: " + (slot == null ? "to be agreed" : slot.toString()) + "\n\n"
                + "We kindly request your assistance in finding a room that meets these requirements.\n\n"
                + "Best regards,\nDepartment Timetable Coordinator\n";
    }

    // ------------------------------------------------------------ queries

    public Timetable getTimetable() { return timetable; }

    public Map<Session, String> getUnscheduled() { return unscheduled; }

    public List<Session> getNoRoomSessions() { return new ArrayList<>(noRoomSessions); }

    public Room findRoom(String id) {
        for (Room r : rooms) {
            if (r.getId().equalsIgnoreCase(id)) {
                return r;
            }
        }
        return null;
    }

    private Instructor findInstructor(String id) {
        for (Instructor i : instructors) {
            if (i.getId().equalsIgnoreCase(id)) {
                return i;
            }
        }
        return null;
    }

    public String getInstructorName(String id) {
        Instructor i = findInstructor(id);
        return i == null ? id : i.getName();
    }

    public String getCourseTitle(String code) {
        for (Course c : courses) {
            if (c.getCode().equals(code)) {
                return c.getTitle();
            }
        }
        return code;
    }

    private String instructorOf(String courseCode) {
        for (Course c : courses) {
            if (c.getCode().equals(courseCode)) {
                return c.getInstructorId();
            }
        }
        return "";
    }

    /** A fixed-time request applies to the theory block (or the lab if there is no theory). */
    private TimeSlot fixedSlotFor(Session s) {
        TimeSlot slot = fixedSlots.get(s.getCourseCode());
        if (slot == null || s.getKind() == 'T') {
            return slot;
        }
        for (Course c : courses) {
            if (c.getCode().equals(s.getCourseCode()) && c.getTheoryHours() == 0) {
                return slot;
            }
        }
        return null;
    }

    /** Rooms in file order, with the requested room first. */
    private List<Room> orderedRooms(Session s) {
        List<Room> ordered = new ArrayList<>(rooms);
        Room wanted = preferredRooms.get(s.getCourseCode());
        if (wanted != null && ordered.remove(wanted)) {
            ordered.add(0, wanted);
        }
        return ordered;
    }
}
