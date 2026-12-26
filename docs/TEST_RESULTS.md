# Test results

Run on 26 December 2026 with `mvn clean package` on Ubuntu 24.04.

| Java version | Tests | Passed | Failed | Skipped |
|---|---|---|---|---|
| OpenJDK 21 | 137 | 137 | 0 | 0 |
| OpenJDK 17 | 137 | 137 | 0 | 0 |

## By test class

| Test class | Tests | Covers |
|---|---|---|
| `ConsoleMenuTest` | 55 | The whole program: setup, every main menu option, every submenu action, invalid input, end of input |
| `ValidatorTest` | 22 | Text, phone, number, and money rules |
| `AuditoriumTest` | 13 | Booking, date conflicts, seat limits |
| `SchoolManagementTest` | 11 | Unique IDs, lookups, bus seats, departments, enrollment |
| `StudentTest` | 11 | Fees, classroom links, student levels |
| `EmployeeTest` | 7 | Salary, check-in, teacher and classroom links |
| `FacilitiesTest` | 7 | Bus, notice board, playground, lab |
| `ClassroomTest` | 6 | Enrollment, replacing and removing the teacher |
| `EquipmentTest` | 5 | Purchase, repair, equipment types |

## Coverage

Measured with JaCoCo: 196 of 196 branches (100%) and 689 of 691 lines (99.7%).

## Mutation check

PIT 1.31.1 made 356 small faults in the code, one at a time. The tests detected 344 (97%). Of the 12 that were missed, ten change only headings, messages, or spacing in the console output. The other two are the link from the auditorium to its school and the `getPlaygrounds()` getter, which no menu option displays.

PIT was run separately and is not part of the build.

## Not tested

The program was not run on Windows or macOS.
