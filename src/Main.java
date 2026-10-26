package src;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Department Course Timetable Management System ===");
        System.out.println("SENG 271 - Checkpoint 1 Initialized Successfully.");
        
        // Temel konsol menü iskeleti
        boolean running = true;
        while (running) {
            System.out.println("\n1. View Timetable");
            System.out.println("2. Check Conflicts");
            System.out.println("3. Exit");
            System.out.print("Select an option: ");
            
            int choice = scanner.nextInt();
            switch (choice) {
                case 1:
                    System.out.println("Timetable view will be implemented in Code v2.");
                    break;
                case 2:
                    System.out.println("Conflict checking algorithm is loading...");
                    break;
                case 3:
                    running = false;
                    System.out.println("Exiting application. Good luck with SENG 271!");
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
        scanner.close();
    }
}