public class Session {
    private String courseCode;
    private char kind;
    private int hours;
    private int expectedStudents;
    private String requiredRoomType;
    private int year;

    public Session(String courseCode, char kind, int hours, int expectedStudents, String requiredRoomType, int year) {
        this.courseCode = courseCode;
        this.kind = kind;
        this.hours = hours;
        this.expectedStudents = expectedStudents;
        this.requiredRoomType = requiredRoomType;
        this.year = year;
    }

    public String getCourseCode() { return courseCode; }
    public char getKind() { return kind; }
    public int getHours() { return hours; }
    public int getExpectedStudents() { return expectedStudents; }
    public String getRequiredRoomType() { return requiredRoomType; }
    public int getYear() { return year; }
    public String getName() { return courseCode + "-" + kind; }
}