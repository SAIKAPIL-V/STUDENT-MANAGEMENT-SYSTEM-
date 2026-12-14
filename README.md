# Student Management System

A Java 17 command-line application for managing student records. It uses object-oriented design, Java collections, input validation, and CSV file storage without external dependencies.

## Features

- Add, list, search by ID or name, update, and delete students.
- Calculate percentages and letter grades; sort records by marks.
- Generate a class performance report with average, highest, lowest, and pass/fail totals.
- Load records at startup and save changes automatically to `student-data.csv`.
- Validate student data and preserve CSV fields containing commas or quotes.
- Start with four sample student records.

## Technologies

- Java 17 or newer
- Core Java, OOP, `ArrayList`, and `HashMap`
- Java NIO file handling and UTF-8 CSV storage
- Plain Java test harness (no third-party dependencies)

## Project files

- `Main.java` — CLI, menu, and input validation
- `Student.java` — student data model and field validation
- `StudentManager.java` — in-memory student operations and reports
- `FileHandler.java` — CSV loading and saving
- `GradeCalculator.java` — percentage, grade, and pass calculations
- `StudentManagerTest.java` — focused tests for operations, validation, and persistence
- `sample-students.csv` — tracked starter records copied on first launch
- `student-data.csv` — local runtime data file (created automatically and git-ignored)

## Setup and execution

Install a JDK 17+ and open a terminal in the project directory.

Compile the application and tests:

```shell
javac Main.java Student.java StudentManager.java FileHandler.java GradeCalculator.java StudentManagerTest.java
```

Run the application:

```shell
java Main
```

Optionally provide a different CSV file path:

```shell
java Main path/to/student-data.csv
```

Run the tests:

```shell
java StudentManagerTest
```

When the default data file is missing, the application initializes it from `sample-students.csv`. All successful add, update, and delete operations are saved immediately. The local data file is ignored by Git so using the application does not modify the starter dataset.

## Validation and grading

IDs must be positive and unique. Names and courses cannot be empty, ages must be from 1 to 120, and marks must be between 0 and 100.

| Marks | Grade |
| --- | --- |
| 90–100 | A+ |
| 80–89.99 | A |
| 70–79.99 | B |
| 60–69.99 | C |
| 50–59.99 | D |
| Below 50 | F |

The pass mark is 50%.
