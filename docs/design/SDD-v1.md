# Software Design Document (SDD v1)
**Project Title:** Department Course Timetable Management System  
**Course:** SENG 271 - Software Project  
**Date:** Week 4-5 Deliverable  

---

## 1. System Architecture & UML Class Diagram
The application is structured using Object-Oriented Programming (OOP) principles in Java, breaking down responsibilities into distinct classes.

### Main Classes & Responsibilities:
- **`Main.java`**: Acts as the entry point, displaying the console-based menu interface and handling user selections (Screen 1 to 7).
- **`Course.java`**: Represents a course entity, storing attributes such as course code, title, year group, assigned instructor, weekly theory/lab hours, student count, and required room type.
- **`Instructor.java`**: Manages instructor details including identifier, name, assigned courses, unavailable time slots, and preferences.
- **`Room.java`**: Represents classrooms and laboratories, storing room ID, type, capacity, and availability.
- **`TimeSlot.java`**: Manages the weekly timetable structure (Monday–Friday, 09:00–17:00, 1-hour slots).
- **`Timetable.java`**: Stores and organizes scheduled sessions separately for each undergraduate year group.
- **`Scheduler.java`**: Implements the automatic scheduling algorithm, checks hard/soft constraints, and detects conflicts.

---

## 2. Automatic Timetable Generation Algorithm (Flowchart Logic)
The scheduling algorithm follows a rule-based deterministic approach:
1. **Load Data:** Read input files (`courses.csv`, `instructors.txt`, `rooms.csv`, `constraints.txt`).
2. **Fixed-Time Processing:** Identify and schedule courses with predefined mandatory times first.
3. **Session Selection:** Select remaining unscheduled theory and laboratory blocks.
4. **Slot & Room Search:** Search for available consecutive time slots and suitable room types matching student capacity constraints.
5. **Constraint Validation:** Verify all hard constraints (HC-01 through HC-09). If a violation occurs, try alternative slots/rooms.
6. **Conflict Handling & Reporting:** If no valid assignment is found, leave the session unassigned, report the issue, and prepare a classroom request draft if applicable.