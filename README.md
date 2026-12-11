# Music School Class Scheduling System (MSCSS)

Java Swing desktop application with file-based storage. No database, no extra libraries and no build step needed.

## Requirements
Java 11 or newer (a JRE is enough; `java -version` must work).

## Run
- Windows: double-click `run.bat` (or run `java -jar MSCSS.jar` in this folder)
- Linux / macOS: `./run.sh`

On first run the app creates a `data` folder next to the jar with starter instruments and rooms. All records are stored there as tab-separated text files (`student.txt`, `teacher.txt`, `room.txt`, `instrument.txt`, `class_session.txt`, `enrollment.txt`). Delete the `data` folder to reset everything.

## Rebuild (optional, needs a JDK)
`build.bat` on Windows or `./build.sh` on Linux/macOS recompiles `src` into `MSCSS.jar`.

## Features
- Add, edit, delete students, teachers, rooms and instruments
- Create, edit and cancel weekly classes
- Blocks teacher clashes, room clashes and classes bigger than the room
- Enrol or remove students; blocks full classes, duplicates and overlapping lessons
- Timetable by teacher, room or student
- Input validation with clear messages

## Tests
`test/LogicTest.java` checks the scheduling rules, storage and validation (28 checks):
`javac -cp MSCSS.jar -d tout test/LogicTest.java && java -Dmscss.data=tmpdata -cp MSCSS.jar:tout LogicTest` (use `;` instead of `:` on Windows)

## Packages
`model`, `dao` (file-based data access), `service` (scheduling rules), `ui` (Swing), `util` (FileDb, Validator), `exception`.
