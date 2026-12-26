package school.ui;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

import school.core.Department;
import school.core.SchoolManagement;
import school.facilities.Auditorium;
import school.facilities.AuditoriumBooking;
import school.facilities.Bus;
import school.facilities.Classroom;
import school.facilities.NoticeBoard;
import school.facilities.Playground;
import school.people.Employee;
import school.people.HigherSecondaryStudent;
import school.people.PrimaryStudent;
import school.people.Student;
import school.people.SupportStaff;
import school.people.Teacher;
import school.util.Validator;

/**
 * The console interface: the first-time setup and the menus. It only reads input and prints results.
 * The rules are in the model classes, and success is printed only after they accept a change.
 */
public class ConsoleMenu {

    /** Keeps a typing mistake during setup from asking for thousands of records. */
    private static final int MAX_SETUP_RECORDS = 100;

    private final ConsoleInput input;
    private final PrintStream out;

    private SchoolManagement school;
    private Auditorium auditorium;
    private NoticeBoard noticeBoard;

    public ConsoleMenu(ConsoleInput input, PrintStream out) {
        this.input = input;
        this.out = out;
    }

    /** Runs the setup and then the main menu until the user exits or the input ends. */
    public void run() {
        try {
            setUpSchool();
            runMainMenu();
        } catch (ConsoleInput.InputClosedException e) {
            out.println();
            out.println("Input ended. Exiting the program.");
        }
    }

    // Setup

    private void setUpSchool() {
        String schoolName = input.readText("Enter School Name: ", "School name");
        String address = input.readText("Enter Address: ", "Address");
        String contactNumber = input.read("Enter Contact Number: ",
                line -> Validator.requirePhone(line, "Contact number"));
        String mediumOfStudy = input.readText("Enter Medium of Study: ", "Medium of study");
        school = new SchoolManagement(schoolName, address, contactNumber, mediumOfStudy);

        auditorium = new Auditorium(
                input.readInt("Enter number of seats in the Auditorium: ", 1, Integer.MAX_VALUE));
        auditorium.addSchool(school);
        school.addPlayground(new Playground(
                input.readPositiveDouble("Enter the area of the Playground (sq. meters): ", "Playground area"),
                "General", false));
        noticeBoard = new NoticeBoard(input.readText("Enter Notice Board In-charge Name: ", "In-charge name"));

        // Employees come before classrooms so that a classroom can be given a registered teacher.
        repeatSetup("Teacher", "How many Teachers? ", this::addTeacher);
        repeatSetup("Support Staff", "How many Support Staff? ", this::addSupportStaff);
        repeatSetup("Classroom", "How many Classrooms? ", this::addClassroom);

        school.setOpen(true);
    }

    private void repeatSetup(String recordName, String question, Runnable addRecord) {
        int count = input.readInt(question, 0, MAX_SETUP_RECORDS);
        for (int i = 1; i <= count; i++) {
            out.println("Enter details for " + recordName + " " + i);
            addRecord.run();
        }
    }

    // Main menu

    private void runMainMenu() {
        boolean running = true;
        while (running) {
            out.println();
            out.println("--- School Management System ---");
            out.println("A- Manage Bus");
            out.println("B- Manage Students");
            out.println("C- Manage Employees");
            out.println("D- Manage Classrooms");
            out.println("E- Manage Notice Board");
            out.println("F- Manage Auditorium");
            out.println("G- Show School Details");
            out.println("H- Exit");
            String choice = input.readLine("Choose an option (A-H): ").toUpperCase(Locale.ROOT);

            try {
                switch (choice) {
                    case "A" -> manageBuses();
                    case "B" -> manageStudents();
                    case "C" -> manageEmployees();
                    case "D" -> manageClassrooms();
                    case "E" -> manageNoticeBoard();
                    case "F" -> manageAuditorium();
                    case "G" -> out.println(school.getDetails());
                    case "H" -> {
                        running = false;
                        out.println("Exiting the program.");
                    }
                    default -> out.println("Invalid option. Please try again.");
                }
            } catch (IllegalArgumentException e) {
                out.println(e.getMessage() + " Nothing was changed.");
            }
        }
    }

    /** Shows a submenu, adds "Go Back" as its last option, and returns the chosen number. */
    private int chooseFrom(String title, String... options) {
        out.println();
        out.println("--- " + title + " ---");
        for (int i = 0; i < options.length; i++) {
            out.println((i + 1) + "- " + options[i]);
        }
        int goBack = options.length + 1;
        out.println(goBack + "- Go Back");
        return input.readInt("Choose an option: ", 1, goBack);
    }

    private void goBack() {
        out.println("Returning to main menu.");
    }

    // A- Buses

    private void manageBuses() {
        switch (chooseFrom("Manage Bus", "Add Bus", "Show Bus Details", "Show Seats")) {
            case 1 -> addBus();
            case 2 -> printAll(school.getBuses(), Bus::getDetails, "No buses have been added.");
            case 3 -> printAll(school.getBuses(), this::describeSeats, "No buses have been added.");
            default -> goBack();
        }
    }

    private void addBus() {
        String busId = readNewId("Enter Bus ID: ", "Bus ID", school::findBus);
        String driverId = input.readText("Enter Driver ID: ", "Driver ID");
        String busNumber = input.readText("Enter Bus Number: ", "Bus number");
        int capacity = input.readInt("Enter Capacity: ", 1, Integer.MAX_VALUE);
        String areas = input.readLine("Enter Areas, separated by commas (blank for none): ");

        Bus bus = new Bus(busId, driverId, busNumber, capacity);
        for (String area : areas.split(",")) {
            if (!area.isBlank()) {
                bus.addArea(area);
            }
        }
        school.addBus(bus);
        out.println("Bus added successfully!");
    }

    private String describeSeats(Bus bus) {
        return String.join(System.lineSeparator(),
                "Bus ID: " + bus.getBusId(),
                "Total Seats: " + bus.getCapacity(),
                "Occupied Seats: " + school.getOccupiedSeats(bus),
                "Available Seats: " + school.getAvailableSeats(bus));
    }

    // B- Students

    private void manageStudents() {
        switch (chooseFrom("Manage Students", "Add Student", "Show Student Details", "Pay Fee")) {
            case 1 -> addStudent();
            case 2 -> printAll(school.getStudents(), Student::getDetails, "No students have been added.");
            case 3 -> payFees();
            default -> goBack();
        }
    }

    private void addStudent() {
        String studentId = readNewId("Enter Student ID: ", "Student ID", school::findStudent);
        String studentName = input.readText("Enter Student Name: ", "Student name");
        Classroom classroom = readOptional("Enter Class ID (blank for none): ", school::requireClassroom);
        String section = input.readText("Enter Section: ", "Section");
        Bus bus = readOptional("Enter Bus ID (blank for none): ", school::requireBusWithFreeSeat);
        String busId = bus == null ? "" : bus.getBusId();
        boolean primary = input.readYesNo("Is this a Primary Student? (yes/no): ");
        BigDecimal totalFees = input.readMoney("Enter Total Fees: ", "Total fees");

        Student student = primary
                ? new PrimaryStudent(studentId, studentName, section, busId, totalFees)
                : new HigherSecondaryStudent(studentId, studentName, section, busId, totalFees);
        school.addStudent(student);
        if (classroom != null) {
            classroom.addStudent(student);
        }
        out.println("Student added successfully!");
    }

    private void payFees() {
        Student student = school.requireStudent(input.readText("Enter Student ID: ", "Student ID"));
        out.println("Remaining fees for " + student.getStudentName() + ": $" + student.getRemainingFees());
        if (student.getRemainingFees().signum() == 0) {
            out.println("There are no fees left to pay.");
            return;
        }
        BigDecimal amount = input.readPositiveMoney("Enter Amount to Pay: ", "Payment");
        student.payFees(amount);
        out.println("Payment of $" + amount + " recorded. Remaining fees: $" + student.getRemainingFees());
    }

    // C- Employees

    private void manageEmployees() {
        switch (chooseFrom("Manage Employees", "Add Employee", "Show Employee Details", "Receive Salary")) {
            case 1 -> addEmployee();
            case 2 -> showEmployees();
            case 3 -> paySalary();
            default -> goBack();
        }
    }

    private void addEmployee() {
        switch (chooseFrom("Add Employee", "Add Teacher", "Add Support Staff")) {
            case 1 -> {
                addTeacher();
                out.println("Teacher added successfully!");
            }
            case 2 -> {
                addSupportStaff();
                out.println("Support Staff added successfully!");
            }
            default -> goBack();
        }
    }

    private void addTeacher() {
        String id = readNewId("Teacher ID: ", "Employee ID", school::findEmployee);
        String name = input.readText("Name: ", "Employee name");
        BigDecimal salary = input.readPositiveMoney("Salary: ", "Salary");
        String departmentId = input.readText("Department ID: ", "Department ID");
        String subject = input.readText("Subject: ", "Subject");
        school.addEmployee(new Teacher(id, name, salary, departmentId, subject));
    }

    private void addSupportStaff() {
        String id = readNewId("Staff ID: ", "Employee ID", school::findEmployee);
        String name = input.readText("Name: ", "Employee name");
        BigDecimal salary = input.readPositiveMoney("Salary: ", "Salary");
        String departmentId = input.readText("Department ID: ", "Department ID");
        String designation = input.readText("Designation: ", "Designation");
        school.addEmployee(new SupportStaff(id, name, salary, departmentId, designation));
    }

    private void showEmployees() {
        out.println("--- Employee Details ---");
        printAll(school.getEmployees(), Employee::getDetails, "No employees have been added.");
        if (!school.getDepartments().isEmpty()) {
            out.println();
            out.println("--- Departments ---");
            printAll(school.getDepartments(), Department::getDetails, "");
        }
    }

    private void paySalary() {
        Employee employee = school.requireEmployee(input.readText("Enter Employee ID: ", "Employee ID"));
        employee.receiveSalary();
        out.println(employee.getEmployeeName() + " has received a salary of $" + employee.getSalary()
                + ". Total received: $" + employee.getTotalSalaryReceived());
    }

    // D- Classrooms

    private void manageClassrooms() {
        switch (chooseFrom("Manage Classrooms",
                "Add Student to Classroom", "Assign Teacher to Classroom", "Show Classroom Details")) {
            case 1 -> enrollStudent();
            case 2 -> assignTeacher();
            case 3 -> {
                out.println("--- Classroom Details ---");
                printAll(school.getClassrooms(), Classroom::getDetails, "No classrooms have been added.");
            }
            default -> goBack();
        }
    }

    private void addClassroom() {
        String classId = readNewId("Class ID: ", "Class ID", school::findClassroom);
        String className = input.readText("Class Name: ", "Class name");
        Teacher teacher = readOptional("Teacher ID (blank to assign later): ", school::requireTeacher);
        String equipmentId = input.readLine("Equipment ID (blank for none): ");

        Classroom classroom = new Classroom(classId, className, equipmentId);
        school.addClassroom(classroom);
        if (teacher != null) {
            classroom.assignTeacher(teacher);
        }
    }

    private void enrollStudent() {
        Classroom classroom = school.requireClassroom(input.readText("Enter Classroom ID: ", "Class ID"));
        Student student = school.requireStudent(input.readText("Enter Student ID to add: ", "Student ID"));
        school.enrollStudent(classroom.getClassId(), student.getStudentId());
        out.println("Added " + student.getStudentName() + " to classroom " + classroom.getClassId() + ".");
    }

    private void assignTeacher() {
        Classroom classroom = school.requireClassroom(input.readText("Enter Classroom ID: ", "Class ID"));
        Teacher teacher = school.requireTeacher(input.readText("Enter Teacher ID to assign: ", "Teacher ID"));
        school.assignTeacher(classroom.getClassId(), teacher.getEmployeeId());
        out.println("Assigned " + teacher.getEmployeeName() + " to classroom " + classroom.getClassId() + ".");
    }

    // E- Notice board

    private void manageNoticeBoard() {
        switch (chooseFrom("Manage Notice Board", "Display Notices", "Add Content to Notice Board")) {
            case 1 -> out.println(noticeBoard.getDetails());
            case 2 -> {
                String content = input.readText("Enter Notice Content: ", "Notice content");
                noticeBoard.addNotice(content);
                out.println("Notice added: " + content);
            }
            default -> goBack();
        }
    }

    // F- Auditorium

    private void manageAuditorium() {
        switch (chooseFrom("Manage Auditorium", "Book Auditorium", "Show Event Details", "Show Seats")) {
            case 1 -> bookAuditorium();
            case 2 -> out.println(auditorium.getEventDetails());
            case 3 -> out.println(auditorium.getSeatDetails());
            default -> goBack();
        }
    }

    private void bookAuditorium() {
        String eventName = input.readText("Enter Event Name: ", "Event name");
        LocalDate date = input.readDate("Enter Event Date (YYYY-MM-DD): ");
        LocalTime time = input.readTime("Enter Event Time (HH:MM): ");
        int participants = input.readInt("Enter Number of Participants: ", 1, Integer.MAX_VALUE);
        AuditoriumBooking booking = auditorium.book(eventName, date, time, participants);
        out.println("Auditorium booked for event: " + booking.getEventName());
        out.println("Date: " + date + ", Time: " + time);
        out.println("Seats booked: " + participants + ". Seats still available: "
                + auditorium.getAvailableSeats(booking));
    }

    // Shared helpers

    /** Reads an ID that no existing record uses. */
    private String readNewId(String prompt, String fieldName, Function<String, ?> finder) {
        return input.read(prompt, line -> {
            String id = Validator.requireText(line, fieldName);
            if (finder.apply(id) != null) {
                throw new IllegalArgumentException(fieldName + " \"" + id + "\" is already in use.");
            }
            return id;
        });
    }

    /** Reads the ID of an existing record, or returns {@code null} for a blank line. */
    private <T> T readOptional(String prompt, Function<String, T> lookup) {
        return input.read(prompt, line -> line.isEmpty() ? null : lookup.apply(line));
    }

    private <T> void printAll(List<T> items, Function<T, String> toText, String emptyMessage) {
        if (items.isEmpty()) {
            out.println(emptyMessage);
        }
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                out.println();
            }
            out.println(toText.apply(items.get(i)));
        }
    }
}
