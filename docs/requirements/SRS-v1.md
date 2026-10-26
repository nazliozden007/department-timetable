{\rtf1\ansi\ansicpg1254\cocoartf2907
\cocoatextscaling0\cocoaplatform0{\fonttbl\f0\fswiss\fcharset0 Helvetica;}
{\colortbl;\red255\green255\blue255;}
{\*\expandedcolortbl;;}
\paperw11900\paperh16840\margl1440\margr1440\vieww11520\viewh8400\viewkind0
\pard\tx720\tx1440\tx2160\tx2880\tx3600\tx4320\tx5040\tx5760\tx6480\tx7200\tx7920\tx8640\pardirnatural\partightenfactor0

\f0\fs24 \cf0 # Software Requirements Specification (SRS v1)\
**Project Title:** Department Course Timetable Management System  \
**Course:** SENG 271 - Software Project  \
**Date:** Week 3 Deliverable  \
\
---\
\
## 1. Introduction\
The objective of this project is to develop a Java-based Department Course Timetable Management System for a four-year undergraduate Software Engineering program. The system assists the Department Course Timetable Coordinator in automatically generating weekly timetables while respecting scheduling constraints and detecting conflicts.\
\
## 2. System Description & Scope\
- **User Role:** Department Course Timetable Coordinator.\
- **Target Audience:** Four undergraduate year groups (Year 1 to Year 4).\
- **Time Window:** Monday to Friday, 09:00 - 17:00 (1-hour slots).\
- **Room Categories:** Classrooms (Theoretical sessions) and Laboratories (Practical sessions).\
\
## 3. Functional Requirements\
- **FR-01 Data Input:** Read course, instructor, room, and constraint data from external files (CSV, TXT).\
- **FR-02 Automatic Generation:** Automatically schedule courses based on hard and soft constraints.\
- **FR-03 View Timetable:** Display timetables by year group and view scheduled/unscheduled sessions.\
- **FR-04 Manual Modification:** Allow manual assignment edits/removals with real-time hard-constraint checks.\
- **FR-05 Conflict Detection:** Identify instructor, room, capacity, and year-group overlapping conflicts.\
- **FR-06 Classroom Requests:** Generate formal request email drafts for unassignable room sessions.\
\
## 4. Constraints Overview\
### 4.1. Hard Constraints (Mandatory - Violations Rejected)\
- **HC-01:** Instructor cannot teach two sessions simultaneously.\
- **HC-02:** Room cannot be assigned to multiple sessions at the same time.\
- **HC-03:** Courses in the same year group cannot overlap.\
- **HC-04:** Sessions must fit within working hours (09:00\'9617:00, Mon\'96Fri).\
- **HC-05:** Room capacity must be greater than or equal to estimated student count.\
- **HC-06:** Session type (Theory/Lab) must match room type (Classroom/Lab).\
- **HC-07:** Sessions cannot be scheduled during instructor unavailable hours.\
- **HC-08:** Predefined fixed-time requirements must be satisfied.\
- **HC-09:** Sessions cannot be placed during room unavailable periods.\
\
### 4.2. Soft Constraints (Preferences - Warnings Issued)\
- **SC-01:** Laboratory sessions should preferably occur after theoretical sessions.\
- **SC-02:** Respect instructor time preferences where possible.\
- **SC-03:** Minimize unnecessary schedule gaps for student year groups.\
- **SC-04:** Multi-hour blocks should be scheduled consecutively.}