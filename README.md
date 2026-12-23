# SENG 271 Team 17 - Department Course Timetable Management System

## Team Members
- Nazlican Ozden (nazliozden007)
- Deniz Metin (denizmetin06)

## How to Run (Java 17 or later, from the repository root)
    javac -d out src/*.java
    java -cp out Main data/demo     # demo dataset
    java -cp out Main               # original team dataset (data/)

## Demo Steps (data/demo), used for the live demo and video
1. `1` load data (shows a warning for the unknown course SENG499)
2. `2` generate, then `3` and `2` to view Year 2
3. Conflict: `6`, `SENG201-T`, `2`, `Tuesday`, `9`, `A101` -> rejected (HC-02)
4. Valid alternative: `6`, `SENG201-T`, `2`, `Thursday`, `9`, `A101`, then `3`, `2`
5. Room shortage: `5`, then `7`, `2`, `y`
6. `8` save the timetable, `0` exit

## Outputs
- output/timetable.txt
- output/classroom_request_<session>.txt

## Documents
- docs/requirements/SRS-final.pdf
- docs/design/SDD-final.pdf (class diagram and flowchart in docs/design/)
- docs/testing/Test-Results.pdf (console logs in docs/testing/outputs/)
- docs/checkpoints/Checkpoint-3-Report.pdf

## Demo Video
Link to be added
