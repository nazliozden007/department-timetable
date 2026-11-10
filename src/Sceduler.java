import java.util.ArrayList;
import java.util.List;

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

    public void loadData() {}
    public void generateTimetable() {}
    public void scheduleFixedRequests() {}
    public void scheduleRemainingSessions() {}
    public void evaluateSoftConstraints(Session session, TimeSlot slot) {}
    public void printUnscheduledReport() {}

    public List<Session> getUnscheduled() {
        return unscheduledSessions;
    }
}