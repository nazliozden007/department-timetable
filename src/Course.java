package src;

public class Course {
    private String courseCode;
    private String courseTitle;
    private int yearGroup;
    private String instructor;
    private int theoryHours;
    private int labHours;
    private int studentCount;
    private String requiredRoomType; // "Classroom" veya "Lab"

    public Course(String courseCode, String courseTitle, int yearGroup, String instructor, int theoryHours, int labHours, int studentCount, String requiredRoomType) {
        this.courseCode = courseCode;
        this.courseTitle = courseTitle;
        this.yearGroup = yearGroup;
        this.instructor = instructor;
        this.theoryHours = theoryHours;
        this.labHours = labHours;
        this.studentCount = studentCount;
        this.requiredRoomType = requiredRoomType;
    }

    public String getCourseCode() { return courseCode; }
    public String getCourseTitle() { return courseTitle; }
    public int getYearGroup() { return yearGroup; }
    public String getInstructor() { return instructor; }
    public int getTheoryHours() { return theoryHours; }
    public int getLabHours() { return labHours; }
    public int getStudentCount() { return studentCount; }
    public String getRequiredRoomType() { return requiredRoomType; }
}