# Software Design Document (SDD v2)
**Project Title:** Department Course Timetable Management System  
**Course:** SENG 271 - Software Project  
**Deliverable:** Checkpoint 1 / SDD v2  

---

## 1. System Architecture & UML Class Diagram

The application is engineered following rigorous Object-Oriented Programming (OOP) principles in Java, enforcing separation of concerns across distinct packages (`model`, `io`, `service`, `ui`).

### Main Classes & Core Responsibilities

1. Main.java: Serves as the application entry point, executing the command-line interface (CLI) main loop and delegating user menu selections to appropriate service controllers.
2. Course.java: Encapsulates course attributes, including course code, title, year group, assigned instructor, weekly theory and laboratory hours, student count, and required room category.
3. Instructor.java: Manages instructor profiles, storing unique identifiers, names, associated course lists, unavailable time slots, and time preferences.
4. Room.java: Represents physical and virtual spaces (classrooms and laboratories), containing room identifier, category type, capacity, and slot availability flags.
5. TimeSlot.java: Models the atomic scheduling block defined by day of the week (Monday to Friday) and discrete hour intervals (09:00 to 17:00).
6. Timetable.java: Manages the master schedule data structure, mapping time slots and rooms separately for each undergraduate year group.
7. Scheduler.java: Implements the core heuristic scheduling engine, executing automated assignment loops, validating hard/soft constraints, and performing conflict analysis.
8. CsvReader.java: Handles file input parsing, robustly reading and validating external data files (courses.csv, rooms.csv) while handling malformed syntax or missing columns.

---

## 2. Component Interaction & Data Flow

1. Initialization Phase: Upon startup, the Main controller instructs the CsvReader utility to parse `courses.csv` and `rooms.csv`, instantiating memory objects for courses, rooms, and constraints.
2. Scheduling Execution Phase: The Scheduler service receives the parsed entity lists, executes fixed-time allocations first, and iteratively places remaining sessions into optimal TimeSlot and Room configurations.
3. Validation & Conflict Layer: During each placement attempt, the engine queries hard constraint rules (HC-01 through HC-09). Successful allocations update the Timetable state; failed allocations trigger fallback logic, conflict logs, and optional email draft generation.

---

## 3. Automatic Timetable Generation Algorithm (Flowchart Logic)

The automated scheduling workflow executes through a deterministic rule-based heuristic approach:

1. Load Data: Read and parse external configuration and dataset files (courses.csv, rooms.csv), validating integer types and relational integrity.
2. Fixed-Time Processing: Identify, validate, and lock courses carrying predefined mandatory time requirements into their designated slots.
3. Session Queue Generation: Queue remaining unscheduled theory and laboratory session blocks based on year group priority and student count descending order.
4. Slot & Room Search: Iterate through available discrete time slots and evaluate matching room categories satisfying minimum student capacity constraints.
5. Constraint Validation: Evaluate all active hard constraints (HC-01 through HC-09). If a rule violation is detected, abort the slot assignment and evaluate alternative combinations.
6. Conflict Handling & Reporting: If all viable permutations fail for a session, leave the item unassigned, log the specific bottleneck reason, and generate a formal classroom expansion request draft.
