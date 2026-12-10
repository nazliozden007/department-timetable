import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        DataLoader loader = new DataLoader();
        Scheduler scheduler = new Scheduler();
        boolean dataLoaded = false;
        int choice = -1;

        while (choice != 0) {
            printMenu();
            String line = in.nextLine().trim();
            try {
                choice = Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number from the menu.");
                continue;
            }

            switch (choice) {
                case 1 -> {
                    loader.loadAllData();
                    List<Course> courses = loader.loadCourses("data/courses.csv");
                    List<Instructor> instructors = loader.loadInstructors("data/instructors.txt");
                    List<Room> rooms = loader.loadRooms("data/rooms.csv");
                    List<String> constraints = loader.getConstraints();
                    scheduler.setData(courses, instructors, rooms);
                    scheduler.setConstraints(constraints);
                    dataLoaded = true;
                    System.out.println("Loaded " + courses.size() + " courses, "
                            + instructors.size() + " instructors, "
                            + rooms.size() + " rooms, "
                            + constraints.size() + " constraints.");
                    for (String w : loader.getWarnings()) {
                        System.out.println("Warning: " + w);
                    }
                }
                case 2 -> {
                    if (!dataLoaded) {
                        System.out.println("Please load input data first (option 1).");
                    } else {
                        scheduler.generateTimetable();
                        System.out.println("Timetable generated. Scheduled sessions: "
                                + scheduler.getTimetable().getAssignments().size()
                                + ", Unscheduled: " + scheduler.getUnscheduled().size()
                                + ", Soft warnings: " + scheduler.getSoftWarnings().size());
                    }
                }
                case 3 -> {
                    System.out.print("Enter year group (1-4): ");
                    String yrStr = in.nextLine().trim();
                    try {
                        int yr = Integer.parseInt(yrStr);
                        List<Assignment> list = scheduler.getTimetable().getTimetableForYear(yr);
                        if (list.isEmpty()) {
                            System.out.println("No scheduled sessions for year " + yr + ".");
                        } else {
                            for (Assignment a : list) {
                                System.out.println(a.getSession().getName() + " | "
                                        + a.getTimeSlot() + " | Room: " + a.getRoom().getId());
                            }
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid year.");
                    }
                }
                case 4 -> {
                    List<Assignment> all = scheduler.getTimetable().getAssignments();
                    if (all.isEmpty()) {
                        System.out.println("No scheduled sessions yet.");
                    } else {
                        for (Assignment a : all) {
                            System.out.println(a.getSession().getName()
                                    + " (Year " + a.getSession().getYear() + ") | "
                                    + a.getTimeSlot() + " | Room: " + a.getRoom().getId());
                        }
                    }
                }
                case 5 -> {
                    scheduler.printUnscheduledReport();
                    if (!scheduler.getSoftWarnings().isEmpty()) {
                        System.out.println("Soft-constraint warnings:");
                        for (String sw : scheduler.getSoftWarnings()) {
                            System.out.println("- " + sw);
                        }
                    }
                }
                case 6 -> {
                    System.out.print("Enter session name to modify/remove (e.g. CSE101-T) or press Enter to cancel: ");
                    String targetName = in.nextLine().trim();
                    if (targetName.isEmpty()) {
                        System.out.println("Cancelled.");
                        break;
                    }
                    Assignment found = null;
                    for (Assignment a : scheduler.getTimetable().getAssignments()) {
                        if (a.getSession().getName().equalsIgnoreCase(targetName)) {
                            found = a;
                            break;
                        }
                    }
                    if (found == null) {
                        System.out.println("Session not found in scheduled assignments: " + targetName);
                        break;
                    }
                    System.out.println("1. Remove assignment");
                    System.out.println("2. Modify assignment (day, startHour, roomId)");
                    System.out.print("Action: ");
                    String act = in.nextLine().trim();
                    if (act.equals("1")) {
                        boolean removed = scheduler.getTimetable().remove(found.getSession());
                        System.out.println(removed ? "Assignment removed." : "Could not remove assignment.");
                    } else if (act.equals("2")) {
                        try {
                            System.out.print("New day (Monday/Tuesday/Wednesday/Thursday/Friday): ");
                            String day = in.nextLine().trim();
                            System.out.print("Start hour (9-16): ");
                            int start = Integer.parseInt(in.nextLine().trim());
                            int hours = found.getSession().getHours();
                            int end = start + hours;
                            System.out.print("Room ID (e.g. D101): ");
                            String roomId = in.nextLine().trim();

                            Room targetRoom = null;
                            for (Room r : scheduler.getRooms()) {
                                if (r.getId().equalsIgnoreCase(roomId)) {
                                    targetRoom = r;
                                    break;
                                }
                            }
                            if (targetRoom == null) {
                                System.out.println("Room not found: " + roomId);
                                break;
                            }
                            TimeSlot newSlot = new TimeSlot(day, start, end);
                            boolean updated = scheduler.getTimetable().modifyAssignment(found.getSession(), newSlot, targetRoom);
                            System.out.println(updated ? "Assignment updated to " + newSlot + " in " + targetRoom.getId() : "Could not update assignment (check constraints/availability).");
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid hour input.");
                        }
                    } else {
                        System.out.println("Invalid action.");
                    }
                }
                case 7 -> {
                    String draft = scheduler.generateClassroomRequestEmail();
                    System.out.println(draft);
                    if (!scheduler.getUnscheduled().isEmpty()) {
                        System.out.print("Save this email to output/classroom_request_draft.txt? (y/n): ");
                        String ans = in.nextLine().trim();
                        if (ans.equalsIgnoreCase("y")) {
                            File outDir = new File("output");
                            if (!outDir.exists()) {
                                outDir.mkdirs();
                            }
                            String emailPath = "output/classroom_request_draft.txt";
                            try (FileWriter fw = new FileWriter(emailPath)) {
                                fw.write(draft);
                                System.out.println("Email draft saved to " + emailPath);
                            } catch (IOException e) {
                                System.out.println("Could not save email draft: " + e.getMessage());
                            }
                        }
                    }
                }
                case 8 -> {
                    File outDir = new File("output");
                    if (!outDir.exists()) {
                        outDir.mkdirs();
                    }
                    String outPath = "output/timetable.txt";
                    ReportGenerator rg = new ReportGenerator();
                    rg.generateTimetableReport(scheduler.getTimetable(), outPath);
                    System.out.println("Timetable saved to " + outPath);
                }
                case 0 -> System.out.println("Goodbye!");
                default -> System.out.println("Unknown option: " + choice);
            }
        }
    }

    private static void printMenu() {
        System.out.println("==================================================");
        System.out.println("DEPARTMENT COURSE TIMETABLE MANAGEMENT SYSTEM");
        System.out.println("Software Engineering Department");
        System.out.println("==================================================");
        System.out.println("1. Load input data");
        System.out.println("2. Generate timetable automatically");
        System.out.println("3. View timetable by year group");
        System.out.println("4. View all scheduled sessions");
        System.out.println("5. View unscheduled sessions and warnings");
        System.out.println("6. Modify / remove an assignment");
        System.out.println("7. Generate classroom request email");
        System.out.println("8. Save timetable to file");
        System.out.println("0. Exit");
        System.out.print("Select an option: ");
    }
}