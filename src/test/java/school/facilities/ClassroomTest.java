package school.facilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static school.TestData.student;
import static school.TestData.teacher;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import school.people.Student;
import school.people.Teacher;

class ClassroomTest {

    private Classroom classroom;

    @BeforeEach
    void createClassroom() {
        classroom = new Classroom("C1", "One", "EQ1");
    }

    @Test
    void aNewClassroomIsEmpty() {
        String details = classroom.getDetails();
        assertTrue(details.contains("Teacher: Not assigned"));
        assertTrue(details.contains("Student Count: 0"));
        assertTrue(details.contains("Students: None"));
        assertTrue(details.contains("Equipment ID: EQ1"));
        assertTrue(new Classroom("C2", "Two", "").getDetails().contains("Equipment ID: None"));
    }

    @Test
    void addingAStudentLinksBothSidesOnce() {
        Student student = student("S1");

        classroom.addStudent(student);
        classroom.addStudent(student);

        assertEquals(1, classroom.getStudentCount());
        assertEquals(List.of(classroom), student.getClassrooms());
        assertTrue(classroom.getDetails().contains("Students: Student S1 (S1)"));
    }

    @Test
    void replacingTheTeacherUpdatesBothTeachers() {
        Teacher first = teacher("T1");
        Teacher second = teacher("T2");
        classroom.addStudent(student("S1"));

        classroom.assignTeacher(first);
        assertEquals(1, first.getStudents().size());

        classroom.assignTeacher(second);

        assertSame(second, classroom.getTeacher());
        assertTrue(first.getClassrooms().isEmpty());
        assertTrue(first.getStudents().isEmpty());
        assertEquals(List.of(classroom), second.getClassrooms());
        assertEquals(1, second.getStudents().size());
        assertTrue(classroom.getDetails().contains("Teacher: Teacher T2 (T2)"));
    }

    @Test
    void assigningTheSameTeacherAgainChangesNothing() {
        Teacher teacher = teacher("T1");
        classroom.assignTeacher(teacher);
        classroom.assignTeacher(teacher);
        assertEquals(List.of(classroom), teacher.getClassrooms());
    }

    @Test
    void removingTheTeacherClearsBothSides() {
        Teacher teacher = teacher("T1");
        classroom.assignTeacher(teacher);

        classroom.removeTeacher();
        classroom.removeTeacher();

        assertNull(classroom.getTeacher());
        assertTrue(teacher.getClassrooms().isEmpty());
    }

    @Test
    void rejectsInvalidDataAndOutsideChanges() {
        assertThrows(IllegalArgumentException.class, () -> new Classroom("", "One", ""));
        assertThrows(IllegalArgumentException.class, () -> new Classroom("C1", " ", ""));
        assertThrows(UnsupportedOperationException.class, () -> classroom.getStudents().add(student("S1")));
    }
}
