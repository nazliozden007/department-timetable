import java.util.ArrayList;
import java.util.List;

public class Course {
    private String code;
    private String title;
    private int year;
    private int students;
    private int theoryHours;
    private int labHours;
    private String instructorId;

    public Course(String code, String title, int year, int students, int theoryHours, int labHours, String instructorId) {
        this.code = code;
        this.title = title;
        this.year = year;
        this.students = students;
        this.theoryHours = theoryHours;
        this.labHours = labHours;
        this.instructorId = instructorId;
    }

    public String getCode() { return code; }
    public String getTitle() { return title; }
    public int getYear() { return year; }
    public int getStudents() { return students; }
    public int getTheoryHours() { return theoryHours; }
    public int getLabHours() { return labHours; }
    public String getInstructorId() { return instructorId; }

    public List<Session> createSessions() {
        return new ArrayList<>();
    }
}