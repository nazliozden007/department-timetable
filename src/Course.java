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
    private String roomType;

    public Course(String code, String title, int year, int students, int theoryHours, int labHours, String instructorId) {
        this(code, title, year, students, theoryHours, labHours, instructorId, "Classroom");
    }

    public Course(String code, String title, int year, int students, int theoryHours, int labHours, String instructorId, String roomType) {
        this.code = code;
        this.title = title;
        this.year = year;
        this.students = students;
        this.theoryHours = theoryHours;
        this.labHours = labHours;
        this.instructorId = instructorId;
        this.roomType = (roomType != null && !roomType.isEmpty()) ? roomType : "Classroom";
    }

    public String getCode() { return code; }
    public String getTitle() { return title; }
    public int getYear() { return year; }
    public int getStudents() { return students; }
    public int getTheoryHours() { return theoryHours; }
    public int getLabHours() { return labHours; }
    public String getInstructorId() { return instructorId; }
    public String getRoomType() { return roomType; }

    public List<Session> createSessions() {
        List<Session> sessions = new ArrayList<>();
        if (theoryHours > 0) {
            sessions.add(new Session(code, 'T', theoryHours, students, roomType, year, instructorId));
        }
        if (labHours > 0) {
            // Laboratory blocks always need a laboratory, whatever the theory room type is.
            String labRoomType = roomType.toLowerCase().contains("lab") ? roomType : "Laboratory";
            sessions.add(new Session(code, 'L', labHours, students, labRoomType, year, instructorId));
        }
        return sessions;
    }
}
