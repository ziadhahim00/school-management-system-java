package school.people;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static school.TestData.money;
import static school.TestData.staff;
import static school.TestData.student;
import static school.TestData.teacher;

import java.util.List;

import org.junit.jupiter.api.Test;

import school.facilities.Classroom;

class EmployeeTest {

    @Test
    void detailsDependOnTheEmployeeType() {
        Employee teacher = teacher("T1");
        Employee staff = staff("E1");

        assertTrue(teacher.getDetails().contains("Teacher ID: T1"));
        assertTrue(teacher.getDetails().contains("Subject: Math"));
        assertTrue(teacher.getDetails().contains("Classrooms: None"));
        assertTrue(staff.getDetails().contains("Support Staff ID: E1"));
        assertTrue(staff.getDetails().contains("Designation: Driver"));
        assertTrue(staff.getDetails().contains("Salary: $3000.00"));
    }

    @Test
    void eachSalaryPaymentIsRecorded() {
        Employee staff = staff("E1");
        assertEquals(money("0.00"), staff.getTotalSalaryReceived());

        staff.receiveSalary();
        staff.receiveSalary();

        assertEquals(money("6000.00"), staff.getTotalSalaryReceived());
        assertTrue(staff.getDetails().contains("Total Salary Received: $6000.00"));
    }

    @Test
    void checkInIsRecorded() {
        Employee staff = staff("E1");
        assertFalse(staff.isCheckedIn());
        assertTrue(staff.getDetails().contains("Checked In: No"));

        staff.checkIn();

        assertTrue(staff.isCheckedIn());
        assertTrue(staff.getDetails().contains("Checked In: Yes"));
    }

    @Test
    void rejectsInvalidData() {
        assertThrows(IllegalArgumentException.class, () -> new Teacher("", "Ann", money("1"), "D1", "Math"));
        assertThrows(IllegalArgumentException.class, () -> new Teacher("T1", " ", money("1"), "D1", "Math"));
        assertThrows(IllegalArgumentException.class, () -> new Teacher("T1", "Ann", money("0"), "D1", "Math"));
        assertThrows(IllegalArgumentException.class, () -> new Teacher("T1", "Ann", money("1"), "", "Math"));
        assertThrows(IllegalArgumentException.class, () -> new Teacher("T1", "Ann", money("1"), "D1", ""));
        assertThrows(IllegalArgumentException.class, () -> new SupportStaff("E1", "Ann", money("1"), "D1", ""));
    }

    @Test
    void teacherAndClassroomStayLinkedInBothDirections() {
        Teacher teacher = teacher("T1");
        Classroom classroom = new Classroom("C1", "One", "");

        teacher.addClassroom(classroom);
        assertSame(teacher, classroom.getTeacher());
        assertTrue(teacher.getDetails().contains("Classrooms: C1"));

        teacher.removeClassroom(classroom);
        assertNull(classroom.getTeacher());
        assertTrue(teacher.getClassrooms().isEmpty());
    }

    @Test
    void removingAClassroomTheTeacherDoesNotHaveChangesNothing() {
        Teacher teacher = teacher("T1");
        Classroom classroom = new Classroom("C1", "One", "");
        classroom.assignTeacher(teacher);

        teacher("T2").removeClassroom(classroom);

        assertSame(teacher, classroom.getTeacher());
    }

    @Test
    void aStudentInTwoOfTheTeachersClassroomsIsListedOnce() {
        Teacher teacher = teacher("T1");
        Classroom first = new Classroom("C1", "One", "");
        Classroom second = new Classroom("C2", "Two", "");
        Student shared = student("S1");
        Student other = student("S2");
        first.assignTeacher(teacher);
        second.assignTeacher(teacher);
        first.addStudent(shared);
        second.addStudent(shared);
        second.addStudent(other);

        assertEquals(List.of(shared, other), teacher.getStudents());
        assertTrue(teacher.getDetails().contains("Students Taught: 2"));
    }
}
