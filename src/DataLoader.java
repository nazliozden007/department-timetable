import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Reads and validates the four input files. Bad records are skipped with a warning. */
public class DataLoader {
    private final List<String> warnings = new ArrayList<>();
    private List<Course> courses = new ArrayList<>();
    private List<Instructor> instructors = new ArrayList<>();
    private List<Room> rooms = new ArrayList<>();
    private List<String> constraints = new ArrayList<>();

    public void loadAllData(String folder) {
        warnings.clear();
        instructors = loadInstructors(folder + "/instructors.txt");
        courses = loadCourses(folder + "/courses.csv");
        rooms = loadRooms(folder + "/rooms.csv");
        constraints = loadConstraints(folder + "/constraints.txt");
    }

    public List<String> getWarnings() { return warnings; }
    public List<Course> getCourses() { return courses; }
    public List<Instructor> getInstructors() { return instructors; }
    public List<Room> getRooms() { return rooms; }
    public List<String> getConstraints() { return constraints; }

    private List<String> readLines(String path) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line.trim());
            }
        } catch (IOException e) {
            warnings.add("Cannot read file " + path + " (missing or unreadable)");
        }
        return lines;
    }

    private void warn(String path, int lineNumber, String message) {
        warnings.add(path + ", line " + lineNumber + ": " + message);
    }

    private List<Course> loadCourses(String path) {
        List<Course> result = new ArrayList<>();
        List<String> lines = readLines(path);
        for (int i = 1; i < lines.size(); i++) {   // line 1 is the header
            if (lines.get(i).isEmpty()) {
                continue;
            }
            String[] p = lines.get(i).split(",");
            if (p.length < 7) {
                warn(path, i + 1, "incomplete record -> skipped");
                continue;
            }
            try {
                String code = p[0].trim();
                String title = p[1].trim();
                int year = Integer.parseInt(p[2].trim());
                String instructorId = p[3].trim();
                int theory = Integer.parseInt(p[4].trim());
                int lab = Integer.parseInt(p[5].trim());
                int students = Integer.parseInt(p[6].trim());
                String roomType = p.length >= 8 ? p[7].trim() : "Classroom";

                if (year < 1 || year > 4 || theory < 0 || lab < 0 || theory > 8 || lab > 8
                        || theory + lab == 0 || students <= 0) {
                    warn(path, i + 1, "invalid value -> skipped");
                } else if (result.stream().anyMatch(c -> c.getCode().equals(code))) {
                    warn(path, i + 1, "duplicate course " + code + " -> skipped");
                } else if (instructors.stream().noneMatch(x -> x.getId().equalsIgnoreCase(instructorId))) {
                    warn(path, i + 1, "unknown instructor \"" + instructorId + "\" -> skipped");
                } else {
                    result.add(new Course(code, title, year, students, theory, lab, instructorId, roomType));
                }
            } catch (NumberFormatException e) {
                warn(path, i + 1, "invalid number -> skipped");
            }
        }
        return result;
    }

    /** Format: roomId,roomType,capacity[,unavailable slots separated by ';'] */
    private List<Room> loadRooms(String path) {
        List<Room> result = new ArrayList<>();
        List<String> lines = readLines(path);
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).isEmpty()) {
                continue;
            }
            String[] p = lines.get(i).split(",");
            if (p.length < 3) {
                warn(path, i + 1, "incomplete record -> skipped");
                continue;
            }
            try {
                String id = p[0].trim();
                int capacity = Integer.parseInt(p[2].trim());
                if (capacity <= 0) {
                    warn(path, i + 1, "invalid capacity -> skipped");
                    continue;
                }
                if (result.stream().anyMatch(r -> r.getId().equalsIgnoreCase(id))) {
                    warn(path, i + 1, "duplicate room " + id + " -> skipped");
                    continue;
                }
                Room room = new Room(id, p[1].trim(), capacity);
                if (p.length >= 4) {
                    List<String> errors = new ArrayList<>();
                    TimeSlot.parseList(p[3], errors).forEach(room::addUnavailableSlot);
                    for (String e : errors) {
                        warn(path, i + 1, "invalid time \"" + e + "\" -> ignored");
                    }
                }
                result.add(room);
            } catch (NumberFormatException e) {
                warn(path, i + 1, "invalid number -> skipped");
            }
        }
        return result;
    }

    /** Format: id|name[|unavailable slots[|preferred slots]] */
    private List<Instructor> loadInstructors(String path) {
        List<Instructor> result = new ArrayList<>();
        List<String> lines = readLines(path);
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).isEmpty() || lines.get(i).startsWith("#")) {
                continue;
            }
            String[] p = lines.get(i).split("\\|");
            if (p.length < 2 || p[0].isBlank()) {
                warn(path, i + 1, "incomplete record -> skipped");
                continue;
            }
            Instructor instructor = new Instructor(p[0].trim(), p[1].trim());
            List<String> errors = new ArrayList<>();
            if (p.length >= 3) {
                TimeSlot.parseList(p[2], errors).forEach(instructor::addUnavailableSlot);
            }
            if (p.length >= 4) {
                TimeSlot.parseList(p[3], errors).forEach(instructor::addPreferredSlot);
            }
            for (String e : errors) {
                warn(path, i + 1, "invalid time \"" + e + "\" -> ignored");
            }
            result.add(instructor);
        }
        return result;
    }

    /** Keeps only requests that have a known type and refer to existing items. */
    private List<String> loadConstraints(String path) {
        List<String> result = new ArrayList<>();
        List<String> lines = readLines(path);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String problem = validateConstraint(line.split("\\|"));
            if (problem == null) {
                result.add(line);
            } else {
                warn(path, i + 1, problem + " -> request ignored");
            }
        }
        return result;
    }

    private String validateConstraint(String[] p) {
        if (p.length < 2) {
            return "incomplete request";
        }
        String type = p[0].trim().toUpperCase();
        String course = p[1].trim();
        if (courses.stream().noneMatch(c -> c.getCode().equals(course))) {
            return "course \"" + course + "\" not found";
        }
        switch (type) {
            case "FIXED_TIME", "INSTRUCTOR_UNAVAIL" -> {
                if (p.length < 5 || TimeSlot.parse(p[2].trim() + " " + p[3].trim() + "-" + p[4].trim()) == null) {
                    return "invalid day or time";
                }
            }
            case "ROOM_REQ" -> {
                if (p.length < 3) {
                    return "room is missing";
                }
                if (rooms.stream().noneMatch(r -> r.getId().equalsIgnoreCase(p[2].trim()))) {
                    return "room \"" + p[2].trim() + "\" not found";
                }
            }
            case "LAB_BEFORE_THEORY" -> { }
            default -> {
                return "unknown request type \"" + type + "\"";
            }
        }
        return null;
    }
}
