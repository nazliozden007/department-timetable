import java.util.ArrayList;
import java.util.List;

public class Course {
    private String code;
    private String title;
    private int year;
    private int students;
    private List<Session> sessions = new ArrayList<>();

    public Course(String code, String title, int year, int students) {
        this.code = code;
        this.title = title;
        this.year = year;
        this.students = students;
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public int getYear() {
        return year;
    }

    public int getStudents() {
        return students;
    }

    public List<Session> getSessions() {
        return sessions;
    }

    public void addSession(Session session) {
        sessions.add(session);
    }
}