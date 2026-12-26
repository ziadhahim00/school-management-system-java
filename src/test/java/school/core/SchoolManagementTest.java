package school.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static school.TestData.staff;
import static school.TestData.student;
import static school.TestData.studentOnBus;
import static school.TestData.teacher;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import school.TestData;
import school.facilities.Bus;
import school.facilities.Classroom;
import school.facilities.Playground;
import school.people.Employee;
import school.people.Student;
import school.people.Teacher;

class SchoolManagementTest {

    private SchoolManagement school;

    @BeforeEach
    void createSchool() {
        school = TestData.school();
    }

    @Test
    void employeesAreStoredAndCanBeFound() {
        Teacher teacher = teacher("T1");
        Employee driver = staff("E1");
        school.addEmployee(teacher);
        school.addEmployee(driver);

        assertEquals(List.of(teacher, driver), school.getEmployees());
        assertSame(teacher, school.findEmployee("t1"));
        assertSame(driver, school.requireEmployee(" E1 "));
        assertNull(school.findEmployee("X"));
    }

    @Test
    void employeesOfOneDepartmentShareIt() {
        Teacher teacher = teacher("T1");
        Employee driver = staff("E1");
        school.addEmployee(teacher);
        school.addEmployee(driver);

        assertEquals(1, school.getDepartments().size());
        Department department = school.findDepartment("D1");
        assertEquals(List.of(teacher, driver), department.getMembers());
        assertEquals("Teacher T1", department.getInchargeName());
        assertTrue(department.getDetails().contains("Members: Teacher T1, Staff E1"));
    }

    @Test
    void employeesJoinADepartmentThatAlreadyExists() {
        Department science = new Department("D1", "Science", "Dr. Lee");
        assertTrue(science.getDetails().contains("Members: None"));
        school.addDepartment(science);
        school.addEmployee(teacher("T1"));

        assertEquals(List.of(science), school.getDepartments());
        assertEquals(1, science.getMembers().size());
        assertEquals("Science", science.getDepartmentName());
    }

    @Test
    void duplicateIdsAreRejectedIgnoringCase() {
        school.addEmployee(teacher("T1"));
        school.addStudent(student("S1"));
        school.addBus(new Bus("B1", "E1", "1234", 10));
        school.addClassroom(new Classroom("C1", "One", ""));

        assertThrows(IllegalArgumentException.class, () -> school.addEmployee(staff("t1")));
        assertThrows(IllegalArgumentException.class, () -> school.addStudent(student("s1")));
        assertThrows(IllegalArgumentException.class, () -> school.addBus(new Bus("b1", "E1", "9999", 10)));
        assertThrows(IllegalArgumentException.class, () -> school.addBus(new Bus("B2", "E1", "1234", 10)));
        assertThrows(IllegalArgumentException.class, () -> school.addClassroom(new Classroom("c1", "Two", "")));
        assertThrows(IllegalArgumentException.class,
                () -> school.addDepartment(new Department("d1", "Other", "Ann")));

        assertEquals(1, school.getEmployees().size());
        assertEquals(1, school.getStudents().size());
        assertEquals(1, school.getBuses().size());
        assertEquals(1, school.getClassrooms().size());
        assertEquals(1, school.getDepartments().size());
        assertEquals(1, school.findDepartment("D1").getMembers().size());
    }

    @Test
    void busSeatsFollowTheStudents() {
        Bus bus = new Bus("B1", "E1", "1234", 2);
        Bus other = new Bus("B2", "E2", "5678", 5);
        school.addBus(bus);
        school.addBus(other);

        school.addStudent(studentOnBus("S1", "b1"));
        school.addStudent(student("S2"));
        assertEquals(1, school.getOccupiedSeats(bus));
        assertEquals(1, school.getAvailableSeats(bus));
        assertEquals(5, school.getAvailableSeats(other));

        school.addStudent(studentOnBus("S3", "B1"));
        assertEquals(0, school.getAvailableSeats(bus));
        assertThrows(IllegalArgumentException.class, () -> school.addStudent(studentOnBus("S4", "B1")));
        assertNull(school.findStudent("S4"));
    }

    @Test
    void studentNeedsAnExistingBus() {
        assertThrows(IllegalArgumentException.class, () -> school.addStudent(studentOnBus("S1", "B9")));
        assertTrue(school.getStudents().isEmpty());
    }

    @Test
    void enrollingLinksStudentClassroomAndTeacher() {
        Classroom classroom = new Classroom("C1", "One", "");
        Student student = student("S1");
        Teacher teacher = teacher("T1");
        school.addClassroom(classroom);
        school.addStudent(student);
        school.addEmployee(teacher);

        school.enrollStudent("c1", "s1");
        school.assignTeacher("C1", "T1");

        assertEquals(List.of(student), classroom.getStudents());
        assertEquals(List.of(classroom), student.getClassrooms());
        assertEquals(List.of(student), teacher.getStudents());
        assertThrows(IllegalArgumentException.class, () -> school.enrollStudent("C1", "S1"));
        assertEquals(1, classroom.getStudentCount());
    }

    @Test
    void linksToUnknownRecordsAreRejected() {
        Classroom classroom = new Classroom("C1", "One", "");
        school.addClassroom(classroom);
        school.addStudent(student("S1"));
        school.addEmployee(staff("E1"));

        assertThrows(IllegalArgumentException.class, () -> school.enrollStudent("C1", "S9"));
        assertThrows(IllegalArgumentException.class, () -> school.enrollStudent("C9", "S1"));
        assertThrows(IllegalArgumentException.class, () -> school.assignTeacher("C1", "T9"));
        Exception notATeacher = assertThrows(IllegalArgumentException.class, () -> school.assignTeacher("C1", "E1"));

        assertTrue(notATeacher.getMessage().contains("is not a teacher"));
        assertEquals(0, classroom.getStudentCount());
        assertNull(classroom.getTeacher());
    }

    @Test
    void detailsShowStatusAndPlayground() {
        assertFalse(school.isOpen());
        assertTrue(school.getDetails().contains("Status: Closed"));
        school.setOpen(true);
        school.addPlayground(new Playground(300, "General", false));

        assertTrue(school.isOpen());
        assertTrue(school.getDetails().contains("School Name: Test School"));
        assertTrue(school.getDetails().contains("Status: Open"));
        assertTrue(school.getDetails().contains("Playground Area: 300.0"));
    }

    @Test
    void rejectsInvalidSchoolData() {
        assertThrows(IllegalArgumentException.class,
                () -> new SchoolManagement("", "Street", "011 555 0100", "English"));
        assertThrows(IllegalArgumentException.class,
                () -> new SchoolManagement("School", "Street", "not a phone", "English"));
    }

    @Test
    void listsCannotBeChangedFromOutside() {
        assertThrows(UnsupportedOperationException.class, () -> school.getStudents().add(student("S1")));
        assertThrows(UnsupportedOperationException.class, () -> school.getEmployees().clear());
    }
}
