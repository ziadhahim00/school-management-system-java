# School Management System

A console application written in Java that manages the daily records of a school: students, employees, classrooms, buses, notices, and auditorium bookings.

It is a compact object-oriented programming project. The focus is on class design, relationships between objects, input validation, and testing. All data is kept in memory while the program runs.

## Features

| Menu | What it does |
|---|---|
| **A. Buses** | Add buses with their areas, and see total, occupied, and available seats |
| **B. Students** | Add primary and higher secondary students, link them to a classroom and a bus, and pay fees |
| **C. Employees** | Add teachers and support staff, list them by department, and record salary payments |
| **D. Classrooms** | Enroll students, assign or replace the teacher, and view the class list |
| **E. Notice board** | Add and display notices |
| **F. Auditorium** | Book events by date and time, with separate seats for each event |
| **G. School details** | Show the school's information, status, and playground |

The program checks every value:

- IDs are unique, ignoring upper and lower case.
- A student can only join a classroom or bus that exists, and a bus cannot be overfilled.
- A payment cannot be larger than the remaining fees.
- Two different events cannot start at the same date and time.
- Invalid input is explained and asked for again. It does not stop the program.
- A success message appears only after the change has been made.

## Getting started

You need **JDK 17 or later**. Run the commands from the project folder.

**With the JDK only**

```bash
javac -d out -sourcepath src/main/java src/main/java/school/Project.java
java -cp out school.Project
```

**With Maven** (also runs the tests)

```bash
mvn package
java -jar target/school-management-system.jar
```

The program first asks for the school's details, then for the teachers, support staff, and classrooms. After that it opens the main menu. Enter `0` for any group you want to skip.

## Example

An excerpt from a real run. The menu lists are left out.

```text
Choose an option (A-H): B
--- Manage Students ---
Choose an option: 3
Enter Student ID: S1
Remaining fees for Lina: $1000.00
Enter Amount to Pay: 1200
Payment of $1200.00 is more than the remaining fees of $1000.00. Nothing was changed.

Choose an option (A-H): D
--- Manage Classrooms ---
Choose an option: 3
--- Classroom Details ---
Class ID: C1
Class Name: Class One
Equipment ID: None
Teacher: Ann (T1)
Student Count: 1
Students: Lina (S1)

Choose an option (A-H): F
--- Manage Auditorium ---
Choose an option: 1
Enter Event Name: Science Fair
Enter Event Date (YYYY-MM-DD): 2027-02-30
Enter a real date as YYYY-MM-DD, such as 2027-03-15. Please try again.
Enter Event Date (YYYY-MM-DD): 2027-03-15
Enter Event Time (HH:MM): 10:00
Enter Number of Participants: 40
Auditorium booked for event: Science Fair
Date: 2027-03-15, Time: 10:00
Seats booked: 40. Seats still available: 60
```

See [docs/EXAMPLE_SESSION.txt](docs/EXAMPLE_SESSION.txt) for the full run, including the setup.

## Class diagram

[![UML class diagram](docs/class-diagram.png)](docs/class-diagram.svg)

The PlantUML source is in [docs/class-diagram.puml](docs/class-diagram.puml).

## Object-oriented concepts

| Concept | Where it is used |
|---|---|
| **Abstraction** | `Student`, `Employee`, and `Equipment` are abstract. Each leaves a method for its subclasses to define. |
| **Inheritance** | `PrimaryStudent` and `HigherSecondaryStudent` extend `Student`. `Teacher` and `SupportStaff` extend `Employee`. `LabEquipment` and `ClassEquipment` extend `Equipment`. |
| **Polymorphism** | `ConsoleMenu` prints a list of `Employee` objects through `getDetails()`, and each type supplies its own text. `Student.getDetails()` calls `getLevel()`, which each subclass overrides. |
| **Encapsulation** | Fields are private and lists are returned as read-only views. State changes only through methods that check the new value, such as `Student.payFees()`. |
| **Composition** | `Auditorium` creates and owns its `AuditoriumBooking` objects. `SchoolManagement` owns its departments and creates one when an employee first needs it. |
| **Aggregation** | `SchoolManagement` holds students, employees, buses, classrooms, and playgrounds. |
| **Association** | `Classroom` and `Student`, and `Classroom` and `Teacher`, refer to each other. Changing one side updates the other. |

## Project structure

```text
src/main/java/school/
├── Project.java      entry point
├── ui/               ConsoleMenu, ConsoleInput
├── core/             SchoolManagement, Department
├── people/           Student, Employee, and their subclasses
├── facilities/       Classroom, Bus, Auditorium, AuditoriumBooking, Playground, NoticeBoard, Lab
├── equipment/        Equipment and its subclasses
└── util/             Validator
```

The `ui` package reads input and prints results. The other packages hold the data and the rules, and never use the console.

## Tests

```bash
mvn test
```

There are 137 JUnit tests. They cover the model classes, the links between them, invalid input, and every option of the main menu. The menu tests run the whole program with typed input and check what it prints. Results are in [docs/TEST_RESULTS.md](docs/TEST_RESULTS.md).

## Limitations

- Data is lost when the program closes.
- Records can be added but not edited or deleted. Classrooms can be added only during setup.
- Bus driver IDs and classroom equipment IDs are stored as typed and are not checked against other records.
- An auditorium booking has a start time but no duration.
- `Lab`, `LabEquipment`, `ClassEquipment`, and employee check-in are implemented and tested but have no menu option.

## Background

This started as a two-student university course project in a single file. This version keeps the original class design, splits it into packages, fixes its functions, and adds validation and tests.
