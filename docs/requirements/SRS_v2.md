# Software Requirements Specification (SRS v2)
**Project Title:** Department Course Timetable Management System  
**Course:** SENG 271 - Software Project  
**Deliverable:** Checkpoint 1 / SRS v2  

---

## 1. Introduction

The objective of this project is to develop a Java-based Department Course Timetable Management System for a four-year undergraduate Software Engineering program. The system assists the Department Course Timetable Coordinator in automatically generating weekly timetables while respecting scheduling constraints, detecting conflicts, and managing input/output data efficiently.

## 2. System Description & Scope

1. User Role: Department Course Timetable Coordinator.
2. Target Audience: Four undergraduate year groups (Year 1 to Year 4 Software Engineering).
3. Time Window: Monday to Friday, 09:00 - 17:00 (1-hour discrete time slots).
4. Room Categories: Classrooms (Theoretical sessions) and Laboratories (Practical sessions).

## 3. Functional Requirements & Use Cases

1. FR-01 Data Input: The system shall read course details, instructor preferences, room capacities, and constraints from external files (courses.csv, rooms.csv).
2. FR-02 Automatic Generation: Automatically schedule courses based on hard and soft constraints.
3. FR-03 View Timetable: Display timetables by year group, instructor, or room, and view scheduled/unscheduled sessions.
4. FR-04 Manual Modification: Allow manual assignment edits/removals with real-time hard-constraint checks.
5. FR-05 Conflict Detection: Identify instructor, room, capacity, and year-group overlapping conflicts.
6. FR-06 Classroom Requests: Generate formal request email drafts or logs for unassignable room sessions.

## 4. Non-Functional Requirements (NFR)

1. NFR-01 Performance: The automatic generation algorithm must produce a valid schedule within 5 seconds.
2. NFR-02 Reliability: The system must gracefully handle malformed CSV inputs without crashing.
3. NFR-03 Usability: The system shall provide an intuitive command-line interface (CLI) menu system.
4. NFR-04 Maintainability: Code must follow Object-Oriented Principles with modular package structures.

## 5. Data Requirements

1. Input Files: courses.csv and rooms.csv containing structured course codes, instructor names, capacities, and hours.
2. Data Integrity: Numeric fields must be validated as positive integers upon parsing.

## 6. Constraints Overview

### 6.1. Hard Constraints (Mandatory - Violations Rejected)

1. HC-01: Instructor cannot teach two sessions simultaneously.
2. HC-02: Room cannot be assigned to multiple sessions at the same time.
3. HC-03: Courses in the same year group cannot overlap.
4. HC-04: Sessions must fit within working hours (09:00 - 17:00, Mon - Fri).
5. HC-05: Room capacity must be greater than or equal to estimated student count.
6. HC-06: Session type (Theory/Lab) must match room type (Classroom/Lab).
7. HC-07: Sessions cannot be scheduled during instructor unavailable hours.
8. HC-08: Predefined fixed-time requirements must be satisfied.
9. HC-09: Sessions cannot be placed during room unavailable periods.

### 6.2. Soft Constraints (Preferences - Warnings Issued)

1. SC-01: Laboratory sessions should preferably occur after theoretical sessions.
2. SC-02: Respect instructor time preferences where possible.
3. SC-03: Minimize unnecessary schedule gaps for student year groups.
4. SC-04: Multi-hour blocks should be scheduled consecutively.
