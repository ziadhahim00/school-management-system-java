package school.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import school.Project;

/** Runs the whole program with typed input and checks what it prints. Input lines are separated by "|". */
class ConsoleMenuTest {

    private static final String SCHOOL =
            "Green Valley|1 Main Street|011 555 0100|English|100|250.5|Sara|";

    /** Teacher T1 (Ann), support staff E1 (Omar), classrooms C1 (Ann) and C2 (no teacher). */
    private static final String SETUP = SCHOOL
            + "1|T1|Ann|5000|D1|Math|"
            + "1|E1|Omar|3000|D2|Driver|"
            + "2|C1|Class One|T1|EQ1|C2|Class Two|||";

    private static final String ADD_BUS = "A|1|B1|E1|1234|2|North Side, Center|";
    private static final String ADD_STUDENT = "B|1|S1|Lina|C1|A|B1|yes|1000|";

    private static String runRaw(String script) {
        InputStream in = new ByteArrayInputStream(script.replace("|", "\n").getBytes());
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream print = new PrintStream(out);
        new ConsoleMenu(new ConsoleInput(in, print), print).run();
        return out.toString().replace(System.lineSeparator(), "\n");
    }

    /** Runs the setup, the given menu input and Exit, and returns what was printed after the setup. */
    private static String run(String menuInput) {
        String output = runRaw(SETUP + menuInput + "H|");
        assertTrue(output.endsWith("Exiting the program.\n"), output);
        return output.substring(output.indexOf("--- School Management System ---"));
    }

    private static int count(String output, String text) {
        return output.split(Pattern.quote(text), -1).length - 1;
    }

    private static void assertContains(String output, String... expected) {
        for (String text : expected) {
            assertTrue(output.contains(text), () -> "Missing \"" + text + "\" in:\n" + output);
        }
    }

    // Main menu

    @Test
    void menusListEveryOption() {
        String output = run("A|4|");
        String mainMenu = """
                --- School Management System ---
                A- Manage Bus
                B- Manage Students
                C- Manage Employees
                D- Manage Classrooms
                E- Manage Notice Board
                F- Manage Auditorium
                G- Show School Details
                H- Exit
                Choose an option (A-H):\s""";
        assertEquals(mainMenu + """

                --- Manage Bus ---
                1- Add Bus
                2- Show Bus Details
                3- Show Seats
                4- Go Back
                Choose an option: Returning to main menu.

                """ + mainMenu + "Exiting the program.\n", output);
    }

    @ParameterizedTest
    @CsvSource({"A,4,Manage Bus", "B,4,Manage Students", "C,4,Manage Employees", "D,4,Manage Classrooms",
            "E,3,Manage Notice Board", "F,4,Manage Auditorium"})
    void goBackReturnsToTheMainMenuWithoutOpeningAnotherMenu(String choice, String goBack, String title) {
        String output = run(choice + "|" + goBack + "|");

        assertContains(output, "--- " + title + " ---", "Returning to main menu.");
        assertEquals(1, count(output, "--- Manage "), "only one submenu may open");
        assertEquals(2, count(output, "--- School Management System ---"));
    }

    @ParameterizedTest
    @CsvSource({"A,2", "B,2", "C,2", "D,3", "E,1", "F,2"})
    void everyActionReturnsToTheMainMenu(String choice, String action) {
        String output = run(choice + "|" + action + "|");
        assertEquals(1, count(output, "--- Manage "));
        assertEquals(2, count(output, "--- School Management System ---"));
    }

    @Test
    void optionGShowsTheSchool() {
        String output = run("G|");
        assertContains(output, "School Name: Green Valley", "Address: 1 Main Street", "Status: Open",
                "Playground Area: 250.5");
        assertEquals(0, count(output, "--- Manage "));
    }

    @Test
    void optionHExitsAndIgnoresTheRest() {
        String output = runRaw(SETUP + "H|G|");
        assertTrue(output.endsWith("Exiting the program.\n"));
        assertFalse(output.contains("Status: Open"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Z", "", "1", "AB", "!"})
    void unknownMainOptionIsReported(String choice) {
        assertContains(run(choice + "|"), "Invalid option. Please try again.");
    }

    @Test
    void mainOptionIgnoresCaseAndSpaces() {
        assertContains(run(" g |"), "School Name: Green Valley");
    }

    @ParameterizedTest
    @ValueSource(strings = {"A", "B", "C", "D", "F"})
    void invalidSubmenuOptionIsAskedAgain(String choice) {
        String output = run(choice + "|x||0|5|-1|99999999999|4|");
        assertEquals(3, count(output, "Enter a valid whole number."));
        assertEquals(3, count(output, "Enter a number from 1 to 4."));
        assertContains(output, "Returning to main menu.");
    }

    // A- Buses

    @Test
    void addedBusIsShownWithItsSeats() {
        String output = run(ADD_BUS + ADD_STUDENT + "A|2|A|3|");
        assertContains(output, "Bus added successfully!", "Driver ID: E1", "Bus Number: 1234",
                "Areas Visited: North Side, Center",
                "Total Seats: 2\nOccupied Seats: 1\nAvailable Seats: 1");
    }

    @Test
    void busWithoutAreasAndEmptyBusList() {
        assertContains(run("A|2|A|3|"), "No buses have been added.");
        assertContains(run("A|1|B1|E1|1234|2||A|2|"), "Areas Visited: No areas added.");
    }

    @Test
    void duplicateBusIdIsAskedAgainAndBadCapacityIsRejected() {
        String output = run(ADD_BUS + "A|1|b1|B2|E1|5678|0|-3|many|20||A|3|");
        assertContains(output, "Bus ID \"b1\" is already in use.", "Enter 1 or more.",
                "Enter a valid whole number.", "Bus ID: B2\nTotal Seats: 20");
        assertEquals(2, count(output, "Bus added successfully!"));
    }

    @Test
    void duplicateBusNumberDoesNotAddABus() {
        String output = run(ADD_BUS + "A|1|B2|E1|1234|20||");
        assertContains(output, "Bus number \"1234\" is already in use. Nothing was changed.");
        assertEquals(1, count(output, "Bus added successfully!"));
    }

    // B- Students

    @Test
    void addedStudentIsLinkedToClassroomAndBus() {
        String output = run(ADD_BUS + ADD_STUDENT + "B|2|D|3|");
        assertContains(output, "Student added successfully!", "Level: Primary", "Classrooms: C1", "Bus ID: B1",
                "Total Fees: $1000.00", "Student Count: 1\nStudents: Lina (S1)");
    }

    @Test
    void studentWithoutClassroomOrBus() {
        String output = run("B|1|S1|Lina||A||no|0|B|2|");
        assertContains(output, "Level: Higher Secondary", "Classrooms: None", "Bus ID: None");
    }

    @Test
    void wrongReferencesAndAnswersAreAskedAgain() {
        String output = run(ADD_BUS + ADD_STUDENT
                + "B|1|S1|S2||Omar|C9|C2|A|B9|B1|maybe|no|abc|-5|10.555|500|B|2|");
        assertContains(output, "Student ID \"S1\" is already in use.", "Student name cannot be empty.",
                "No classroom found with ID \"C9\".", "No bus found with ID \"B9\".", "Answer yes or no.",
                "Enter a number, such as 1500 or 1500.50.", "Total fees cannot be negative or empty.",
                "Total fees can have at most two decimal places.", "Total Fees: $500.00");
        assertEquals(2, count(output, "Student added successfully!"));
    }

    @Test
    void aFullBusIsRefused() {
        String output = run("A|1|B1|E1|1234|1||" + ADD_STUDENT + "B|1|S2|Omar||A|B1||no|0|A|3|");
        assertContains(output, "Bus B1 has no free seats.", "Occupied Seats: 1\nAvailable Seats: 0");
    }

    @Test
    void feesArePaidAndTheBalanceIsUpdated() {
        String output = run(ADD_BUS + ADD_STUDENT + "B|3|S1|400|B|3|S1|600|B|3|S1|B|2|");
        assertContains(output, "Payment of $400.00 recorded. Remaining fees: $600.00",
                "Payment of $600.00 recorded. Remaining fees: $0.00", "There are no fees left to pay.",
                "Paid: $1000.00\nRemaining: $0.00");
    }

    @Test
    void invalidPaymentsAreNotRecorded() {
        String output = run(ADD_BUS + ADD_STUDENT + "B|3|S9|B|3|S1|1000.01|B|3|S1|0|-1|x|1|");
        assertContains(output, "No student found with ID \"S9\". Nothing was changed.",
                "is more than the remaining fees of $1000.00. Nothing was changed.",
                "Payment must be greater than zero.", "Payment of $1.00 recorded.");
        assertEquals(1, count(output, "recorded."));
    }

    @Test
    void emptyStudentList() {
        assertContains(run("B|2|"), "No students have been added.");
    }

    // C- Employees

    @Test
    void employeesFromSetupAndMenuAreShown() {
        String output = run("C|1|1|T2|Badr|4500.5|D1|Physics|C|1|2|E2|Huda|2500|D2|Librarian|C|2|");
        assertContains(output, "Teacher added successfully!", "Support Staff added successfully!",
                "Teacher ID: T1", "Name: Ann", "Teacher ID: T2", "Salary: $4500.50", "Subject: Physics",
                "Support Staff ID: E1", "Designation: Driver", "Designation: Librarian",
                "Members: Ann, Badr", "Members: Omar, Huda");
    }

    @Test
    void employeeTypeIsCheckedBeforeTheDetails() {
        String output = run("C|1|7|3|");
        assertContains(output, "Enter a number from 1 to 3.", "Returning to main menu.");
        assertFalse(output.contains("Teacher ID: "));
    }

    @Test
    void duplicateEmployeeIdAndInvalidSalaryAreAskedAgain() {
        String output = run("C|1|1|E1|T2|Badr|0|-1|lots|4500|D1|Physics|");
        assertContains(output, "Employee ID \"E1\" is already in use.", "Salary must be greater than zero.",
                "Salary cannot be negative or empty.", "Teacher added successfully!");
    }

    @Test
    void salaryIsRecordedForExistingEmployeesOnly() {
        String output = run("C|3|X9|C|3|t1|C|3|T1|");
        assertContains(output, "No employee found with ID \"X9\". Nothing was changed.",
                "Ann has received a salary of $5000.00. Total received: $10000.00");
        assertEquals(2, count(output, "has received a salary"));
    }

    // D- Classrooms

    @Test
    void enrollingAndAssigningChangeTheClassroom() {
        String output = run(ADD_BUS + ADD_STUDENT + "D|1|C2|S1|D|2|C2|T1|D|3|");
        assertContains(output, "Added Lina to classroom C2.", "Assigned Ann to classroom C2.",
                "Class ID: C2\nClass Name: Class Two\nEquipment ID: None\nTeacher: Ann (T1)\n"
                        + "Student Count: 1\nStudents: Lina (S1)");
    }

    @Test
    void failedClassroomChangesDoNotReportSuccess() {
        String output = run(ADD_BUS + ADD_STUDENT + "D|1|C9|D|1|C1|S9|D|1|C1|S1|D|2|C1|E1|D|2|C1|T9|");
        assertContains(output, "No classroom found with ID \"C9\".", "No student found with ID \"S9\".",
                "Lina is already in classroom C1.", "Employee E1 is not a teacher.",
                "No employee found with ID \"T9\".");
        assertFalse(output.contains("Added Lina"));
        assertFalse(output.contains("Assigned"));
        assertEquals(5, count(output, "Nothing was changed."));
    }

    // E- Notice board

    @Test
    void noticesAreStoredAndDisplayed() {
        String output = run("E|1|E|2||Exams start Sunday|E|2|Trip on Monday|E|1|");
        assertContains(output, "No news or events to display.", "Notice content cannot be empty.",
                "Notice added: Exams start Sunday", "In-charge: Sara",
                "- Exams start Sunday\n- Trip on Monday");
    }

    // F- Auditorium

    @Test
    void auditoriumBookingsKeepTheirOwnSeats() {
        String output = run("F|3|F|1|Play|2027-03-15|10:00|30|F|1|Talk|2027-03-16|10:00|40|F|2|F|3|");
        assertContains(output, "All seats are available.", "Auditorium booked for event: Play",
                "Seats booked: 30. Seats still available: 70", "Seats Occupied: 30/100", "Seats Occupied: 40/100",
                "Play (2027-03-15 10:00): 70 seats available", "Talk (2027-03-16 10:00): 60 seats available");
    }

    @Test
    void conflictingOrOversizedBookingIsRefused() {
        String output = run("F|1|Play|2027-03-15|10:00|30|F|1|Talk|2027-03-15|10:00|5|"
                + "F|1|Gala|2027-03-17|10:00|101|F|2|");
        assertContains(output, "already booked for \"Play\"", "Not enough seats: 101 requested, 100 available.");
        assertEquals(1, count(output, "Auditorium booked for event"));
        assertEquals(1, count(output, "Seats Occupied: "));
    }

    @Test
    void invalidDatesAndTimesAreAskedAgain() {
        String output = run("F|1|Play|Monday|2027-02-30|2027-03-15|25:00|9am|09:30|0|10|F|2|");
        assertEquals(2, count(output, "Enter a real date"));
        assertEquals(2, count(output, "Enter a 24-hour time"));
        assertContains(output, "Enter 1 or more.", "Event Date: 2027-03-15\nEvent Time: 09:30");
    }

    // Setup and program start

    @Test
    void setupAssignsTheChosenTeacherToTheClassroom() {
        assertContains(run("D|3|"),
                "Class ID: C1\nClass Name: Class One\nEquipment ID: EQ1\nTeacher: Ann (T1)\n",
                "Students: None\n\nClass ID: C2\nClass Name: Class Two\nEquipment ID: None\nTeacher: Not assigned\n");
    }

    @Test
    void invalidSetupValuesAreAskedAgain() {
        String output = runRaw("|Green Valley|1 Main Street|phone|011 555 0100|English|abc|0|100|-2|big|250|Sara|"
                + "-1|101|1|T1|Ann|5000|D1|Math|"
                + "1|T1|E1|Omar|3000|D2|Driver|"
                + "2|C1|One|X9|E1|T1||C1|C2|Two|||G|H|");
        assertContains(output, "School name cannot be empty.", "Contact number must be a phone number",
                "Playground area must be a number greater than zero.", "Enter a number from 0 to 100.",
                "Employee ID \"T1\" is already in use.", "No employee found with ID \"X9\".",
                "Employee E1 is not a teacher.", "Class ID \"C1\" is already in use.", "Status: Open");
        assertTrue(output.endsWith("Exiting the program.\n"));
    }

    @Test
    void setupWithNoRecordsShowsEmptyLists() {
        String output = runRaw(SCHOOL + "0|0|0|C|2|D|3|H|");
        assertContains(output, "No employees have been added.", "No classrooms have been added.");
        assertFalse(output.contains("--- Departments ---"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "Green Valley|", SETUP, SETUP + "B|1|S1|"})
    void endOfInputClosesTheProgramNormally(String script) {
        assertTrue(runRaw(script).endsWith("Input ended. Exiting the program.\n"));
    }

    @Test
    void mainRunsTheProgram() {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream((SETUP + "H|").replace("|", "\n").getBytes()));
            System.setOut(new PrintStream(out));
            Project.main(new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        assertContains(out.toString(), "--- School Management System ---", "Exiting the program.");
    }
}
