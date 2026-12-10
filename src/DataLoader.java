import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DataLoader {
    private final List<String> warnings = new ArrayList<>();
    private final List<String> constraints = new ArrayList<>();

    public List<String> getWarnings() {
        return warnings;
    }

    public List<String> getConstraints() {
        return constraints;
    }

    public void loadAllData() {
        warnings.clear();
        constraints.clear();
        loadCourses("data/courses.csv");
        loadRooms("data/rooms.csv");
        loadInstructors("data/instructors.txt");
        loadConstraints("data/constraints.txt");
    }

    public List<Course> loadCourses(String filePath) {
        List<Course> courses = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNumber = 0;
            while ((line = br.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 || line.trim().isEmpty()) {
                    continue;
                }
                if (!validateRecord(line)) {
                    warnings.add(filePath + ", line " + lineNumber + ": invalid record -> skipped");
                    continue;
                }
                String[] parts = line.split(",");
                try {
                    String code = parts[0].trim();
                    String title = parts[1].trim();
                    int year = Integer.parseInt(parts[2].trim());
                    String instructorId = parts[3].trim();
                    int theoryHours = Integer.parseInt(parts[4].trim());
                    int labHours = Integer.parseInt(parts[5].trim());
                    int students = Integer.parseInt(parts[6].trim());
                    String roomType = parts.length >= 8 ? parts[7].trim() : "Classroom";

                    if (year < 1 || year > 4 || theoryHours < 0 || labHours < 0 || students <= 0) {
                        warnings.add(filePath + ", line " + lineNumber + ": invalid value -> skipped");
                        continue;
                    }
                    courses.add(new Course(code, title, year, students, theoryHours, labHours, instructorId, roomType));
                } catch (NumberFormatException e) {
                    warnings.add(filePath + ", line " + lineNumber + ": invalid number -> skipped");
                }
            }
        } catch (IOException e) {
            warnings.add("Cannot read file " + filePath + ": " + e.getMessage());
        }
        return courses;
    }

    public List<Room> loadRooms(String filePath) {
        List<Room> rooms = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNumber = 0;
            while ((line = br.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 || line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length < 3) {
                    warnings.add(filePath + ", line " + lineNumber + ": missing fields -> skipped");
                    continue;
                }
                try {
                    String id = parts[0].trim();
                    String type = parts[1].trim();
                    int capacity = Integer.parseInt(parts[2].trim());
                    if (capacity <= 0) {
                        warnings.add(filePath + ", line " + lineNumber + ": invalid capacity -> skipped");
                        continue;
                    }
                    rooms.add(new Room(id, type, capacity));
                } catch (NumberFormatException e) {
                    warnings.add(filePath + ", line " + lineNumber + ": invalid capacity -> skipped");
                }
            }
        } catch (IOException e) {
            warnings.add("Cannot read file " + filePath + ": " + e.getMessage());
        }
        return rooms;
    }

    public List<Instructor> loadInstructors(String filePath) {
        List<Instructor> instructors = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNumber = 0;
            while ((line = br.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|");
                if (parts.length < 2) {
                    warnings.add(filePath + ", line " + lineNumber + ": missing fields -> skipped");
                    continue;
                }
                String id = parts[0].trim();
                String name = parts[1].trim();
                instructors.add(new Instructor(id, name));
            }
        } catch (IOException e) {
            warnings.add("Cannot read file " + filePath + ": " + e.getMessage());
        }
        return instructors;
    }

    public List<String> loadConstraints(String filePath) {
        constraints.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNumber = 0;
            while ((line = br.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                String[] parts = trimmed.split("\\|");
                if (parts.length < 2) {
                    warnings.add(filePath + ", line " + lineNumber + ": invalid constraint format -> skipped");
                    continue;
                }
                constraints.add(trimmed);
            }
        } catch (IOException e) {
            warnings.add("Cannot read file " + filePath + ": " + e.getMessage());
        }
        return constraints;
    }

    public boolean validateRecord(String line) {
        if (line == null || line.trim().isEmpty()) {
            return false;
        }
        String[] parts = line.split(",");
        return parts.length >= 7;
    }
}