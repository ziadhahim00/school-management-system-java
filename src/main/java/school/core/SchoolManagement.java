package school.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import school.facilities.Bus;
import school.facilities.Classroom;
import school.facilities.Playground;
import school.people.Employee;
import school.people.Student;
import school.people.Teacher;
import school.util.Validator;

/**
 * The school and everything registered in it. This class keeps IDs unique (ignoring upper and lower case)
 * and makes sure that records only refer to other records that exist.
 */
public class SchoolManagement {

    private static final String DEFAULT_DEPARTMENT_NAME = "General";

    private final String schoolName;
    private final String address;
    private final String contactNumber;
    private final String mediumOfStudy;
    private boolean open;
    private final List<Department> departments = new ArrayList<>();
    private final List<Employee> employees = new ArrayList<>();
    private final List<Student> students = new ArrayList<>();
    private final List<Bus> buses = new ArrayList<>();
    private final List<Playground> playgrounds = new ArrayList<>();
    private final List<Classroom> classrooms = new ArrayList<>();

    public SchoolManagement(String schoolName, String address, String contactNumber, String mediumOfStudy) {
        this.schoolName = Validator.requireText(schoolName, "School name");
        this.address = Validator.requireText(address, "Address");
        this.contactNumber = Validator.requirePhone(contactNumber, "Contact number");
        this.mediumOfStudy = Validator.requireText(mediumOfStudy, "Medium of study");
    }

    // Registration

    public void addDepartment(Department department) {
        requireNew(findDepartment(department.getDepartmentId()), "Department ID", department.getDepartmentId());
        departments.add(department);
    }

    /**
     * Registers an employee and adds them to their department. A department that does not exist yet is created
     * with this employee in charge.
     */
    public void addEmployee(Employee employee) {
        requireNew(findEmployee(employee.getEmployeeId()), "Employee ID", employee.getEmployeeId());
        Department department = findDepartment(employee.getDepartmentId());
        if (department == null) {
            department = new Department(
                    employee.getDepartmentId(), DEFAULT_DEPARTMENT_NAME, employee.getEmployeeName());
            departments.add(department);
        }
        employees.add(employee);
        department.addMember(employee);
    }

    /** Registers a student. A student who uses a bus needs a registered bus with a free seat. */
    public void addStudent(Student student) {
        requireNew(findStudent(student.getStudentId()), "Student ID", student.getStudentId());
        if (student.usesBus()) {
            requireBusWithFreeSeat(student.getBusId());
        }
        students.add(student);
    }

    public void addBus(Bus bus) {
        requireNew(findBus(bus.getBusId()), "Bus ID", bus.getBusId());
        requireNew(findById(buses, Bus::getBusNumber, bus.getBusNumber()), "Bus number", bus.getBusNumber());
        buses.add(bus);
    }

    public void addPlayground(Playground playground) {
        playgrounds.add(playground);
    }

    public void addClassroom(Classroom classroom) {
        requireNew(findClassroom(classroom.getClassId()), "Class ID", classroom.getClassId());
        classrooms.add(classroom);
    }

    // Links between records

    public void enrollStudent(String classId, String studentId) {
        Classroom classroom = requireClassroom(classId);
        Student student = requireStudent(studentId);
        if (classroom.getStudents().contains(student)) {
            throw new IllegalArgumentException(student.getStudentName() + " is already in classroom "
                    + classroom.getClassId() + ".");
        }
        classroom.addStudent(student);
    }

    public void assignTeacher(String classId, String teacherId) {
        Classroom classroom = requireClassroom(classId);
        classroom.assignTeacher(requireTeacher(teacherId));
    }

    // Bus seats

    public int getOccupiedSeats(Bus bus) {
        return (int) students.stream()
                .filter(student -> student.getBusId().equalsIgnoreCase(bus.getBusId()))
                .count();
    }

    public int getAvailableSeats(Bus bus) {
        return bus.getCapacity() - getOccupiedSeats(bus);
    }

    public Bus requireBusWithFreeSeat(String busId) {
        Bus bus = requireFound(findBus(busId), "bus", busId);
        if (getAvailableSeats(bus) == 0) {
            throw new IllegalArgumentException("Bus " + bus.getBusId() + " has no free seats.");
        }
        return bus;
    }

    // Lookup: find... returns null when there is no match, require... throws

    public Department findDepartment(String departmentId) {
        return findById(departments, Department::getDepartmentId, departmentId);
    }

    public Employee findEmployee(String employeeId) {
        return findById(employees, Employee::getEmployeeId, employeeId);
    }

    public Student findStudent(String studentId) {
        return findById(students, Student::getStudentId, studentId);
    }

    public Bus findBus(String busId) {
        return findById(buses, Bus::getBusId, busId);
    }

    public Classroom findClassroom(String classId) {
        return findById(classrooms, Classroom::getClassId, classId);
    }

    public Employee requireEmployee(String employeeId) {
        return requireFound(findEmployee(employeeId), "employee", employeeId);
    }

    public Teacher requireTeacher(String teacherId) {
        if (requireEmployee(teacherId) instanceof Teacher teacher) {
            return teacher;
        }
        throw new IllegalArgumentException("Employee " + teacherId + " is not a teacher.");
    }

    public Student requireStudent(String studentId) {
        return requireFound(findStudent(studentId), "student", studentId);
    }

    public Classroom requireClassroom(String classId) {
        return requireFound(findClassroom(classId), "classroom", classId);
    }

    private static <T> T findById(List<T> items, Function<T, String> idOf, String id) {
        String wanted = Validator.optionalText(id);
        return items.stream().filter(item -> idOf.apply(item).equalsIgnoreCase(wanted)).findFirst().orElse(null);
    }

    private static <T> T requireFound(T item, String type, String id) {
        if (item == null) {
            throw new IllegalArgumentException("No " + type + " found with ID \"" + id + "\".");
        }
        return item;
    }

    private static void requireNew(Object existing, String fieldName, String value) {
        if (existing != null) {
            throw new IllegalArgumentException(fieldName + " \"" + value + "\" is already in use.");
        }
    }

    // School details

    public String getDetails() {
        List<String> lines = new ArrayList<>(List.of(
                "School Name: " + schoolName,
                "Address: " + address,
                "Contact Number: " + contactNumber,
                "Medium of Study: " + mediumOfStudy,
                "Status: " + (open ? "Open" : "Closed")));
        playgrounds.forEach(playground -> lines.add(playground.getDetails()));
        return String.join(System.lineSeparator(), lines);
    }

    public void setOpen(boolean open) {
        this.open = open;
    }

    public boolean isOpen() {
        return open;
    }

    public List<Department> getDepartments() {
        return Collections.unmodifiableList(departments);
    }

    public List<Employee> getEmployees() {
        return Collections.unmodifiableList(employees);
    }

    public List<Student> getStudents() {
        return Collections.unmodifiableList(students);
    }

    public List<Bus> getBuses() {
        return Collections.unmodifiableList(buses);
    }

    public List<Playground> getPlaygrounds() {
        return Collections.unmodifiableList(playgrounds);
    }

    public List<Classroom> getClassrooms() {
        return Collections.unmodifiableList(classrooms);
    }
}
