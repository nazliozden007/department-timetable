import java.util.List;
import java.util.Scanner;

/** Command-line menu. Optional argument: the input folder (default "data"). */
public class Main {
    private static final Scanner in = new Scanner(System.in);
    private static final DataLoader loader = new DataLoader();
    private static final Scheduler scheduler = new Scheduler();
    private static final ReportGenerator reports = new ReportGenerator(scheduler);

    public static void main(String[] args) {
        String folder = args.length > 0 ? args[0] : "data";
        boolean loaded = false;
        boolean generated = false;

        while (true) {
            printMenu();
            String choice = read();
            if (choice.equals("0")) {
                System.out.println("Goodbye!");
                return;
            }
            if (choice.equals("1")) {
                loaded = loadData(folder);
                generated = false;
            } else if (!choice.matches("[2-8]")) {
                System.out.println("Please enter a number from the menu.");
            } else if (!loaded) {
                System.out.println("Please load input data first (option 1).");
            } else if (choice.equals("2")) {
                scheduler.generateTimetable();
                generated = true;
                System.out.println("Timetable generated. Scheduled: "
                        + scheduler.getTimetable().getAssignments().size()
                        + ", Unscheduled: " + scheduler.getUnscheduled().size()
                        + ", Soft warnings: " + scheduler.getSoftWarnings().size());
            } else if (!generated) {
                System.out.println("Please generate the timetable first (option 2).");
            } else {
                switch (choice) {
                    case "3" -> viewYear();
                    case "4" -> printAssignments(scheduler.getTimetable().getAssignments());
                    case "5" -> System.out.print(reports.formatProblems());
                    case "6" -> modify();
                    case "7" -> classroomRequest();
                    default -> {
                        if (reports.save(reports.buildTimetableReport(), "output/timetable.txt")) {
                            System.out.println("Timetable saved to output/timetable.txt");
                        }
                    }
                }
            }
        }
    }

    /** Returns the next input line; end of input means exit. */
    private static String read() {
        return in.hasNextLine() ? in.nextLine().trim() : "0";
    }

    private static boolean loadData(String folder) {
        loader.loadAllData(folder);
        scheduler.setData(loader.getCourses(), loader.getInstructors(), loader.getRooms());
        scheduler.setConstraints(loader.getConstraints());
        System.out.println("Loaded " + loader.getCourses().size() + " courses, "
                + loader.getInstructors().size() + " instructors, "
                + loader.getRooms().size() + " rooms, "
                + loader.getConstraints().size() + " requests.");
        loader.getWarnings().forEach(w -> System.out.println("Warning: " + w));
        if (loader.getCourses().isEmpty() || loader.getRooms().isEmpty()) {
            System.out.println("Error: courses and rooms are required. Fix the input files and load again.");
            return false;
        }
        return true;
    }

    private static void printAssignments(List<Assignment> list) {
        if (list.isEmpty()) {
            System.out.println("No scheduled sessions.");
        }
        list.forEach(a -> System.out.println(reports.formatAssignment(a)));
    }

    private static void viewYear() {
        System.out.print("Enter year group (1-4): ");
        String year = read();
        if (!year.matches("[1-4]")) {
            System.out.println("Invalid year group.");
            return;
        }
        int y = Integer.parseInt(year);
        printAssignments(scheduler.getTimetable().getTimetableForYear(y));
        scheduler.getUnscheduled().forEach((s, reason) -> {
            if (s.getYear() == y) {
                System.out.println("Not scheduled: " + s.getName() + " -> see option 5");
            }
        });
    }

    private static void modify() {
        System.out.print("Session to modify/remove (e.g. CSE101-T), Enter to cancel: ");
        String name = read();
        if (name.isEmpty()) {
            return;
        }
        Assignment current = scheduler.getTimetable().find(name);
        if (current == null) {
            System.out.println("Session not found in scheduled assignments: " + name);
            return;
        }
        System.out.println("Current: " + reports.formatAssignment(current));
        System.out.print("1. Remove  2. Move\nAction: ");
        String action = read();
        if (action.equals("1")) {
            scheduler.removeAssignment(current);
            System.out.println("Assignment removed.");
            return;
        }
        if (!action.equals("2")) {
            System.out.println("Invalid action.");
            return;
        }
        System.out.print("New day (Monday-Friday): ");
        String day = read();
        System.out.print("Start hour (9-16): ");
        int start = TimeSlot.parseHour(read());
        System.out.print("Room ID: ");
        String roomId = read();
        Room room = scheduler.findRoom(roomId);
        if (start < 0) {
            System.out.println("Invalid hour input. The current assignment is kept.");
            return;
        }
        if (room == null) {
            System.out.println("Room not found: " + roomId + ". The current assignment is kept.");
            return;
        }
        TimeSlot slot = new TimeSlot(day, start, start + current.getSession().getHours());
        String violation = scheduler.checkMove(current, slot, room);
        if (violation != null) {
            System.out.println("Modification REJECTED - " + violation);
            System.out.println("The current assignment is kept.");
            return;
        }
        List<String> soft = scheduler.checkSoftConstraints(current.getSession(), slot);
        if (!soft.isEmpty()) {
            soft.forEach(w -> System.out.println("Warning " + w));
            System.out.print("Apply the change anyway? (y/n): ");
            if (!read().equalsIgnoreCase("y")) {
                System.out.println("The current assignment is kept.");
                return;
            }
        }
        scheduler.move(current, slot, room);
        System.out.println("Assignment updated: " + current.getSession().getName() + " -> "
                + slot + " in " + room.getId());
    }

    private static void classroomRequest() {
        List<Session> list = scheduler.getNoRoomSessions();
        if (list.isEmpty()) {
            System.out.println("No session is missing a suitable room. A request is not needed.");
            return;
        }
        System.out.println("Sessions without a suitable room:");
        for (int i = 0; i < list.size(); i++) {
            Session s = list.get(i);
            System.out.println((i + 1) + ". " + s.getName() + " (" + s.getExpectedStudents()
                    + " students, " + s.getRequiredRoomType() + ", " + s.getHours() + " h)");
        }
        System.out.print("Select a session: ");
        String pick = read();
        if (!pick.matches("\\d{1,3}") || Integer.parseInt(pick) < 1 || Integer.parseInt(pick) > list.size()) {
            System.out.println("Invalid selection.");
            return;
        }
        Session s = list.get(Integer.parseInt(pick) - 1);
        String draft = scheduler.generateClassroomRequestEmail(s);
        System.out.println("------------------- EMAIL DRAFT -------------------");
        System.out.print(draft);
        System.out.println("---------------------------------------------------");
        System.out.print("Save this email to a file? (y/n): ");
        if (read().equalsIgnoreCase("y")) {
            String path = "output/classroom_request_" + s.getName() + ".txt";
            if (reports.save(draft, path)) {
                System.out.println("Saved to " + path);
            }
        }
    }

    private static void printMenu() {
        System.out.println("""
                ==================================================
                DEPARTMENT COURSE TIMETABLE MANAGEMENT SYSTEM
                Software Engineering Department
                ==================================================
                1. Load input data
                2. Generate timetable automatically
                3. View timetable by year group
                4. View all scheduled sessions
                5. View unscheduled sessions and warnings
                6. Modify / remove an assignment
                7. Generate classroom request email
                8. Save timetable to file
                0. Exit""");
        System.out.print("Select an option: ");
    }
}
