package school.people;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static school.TestData.money;
import static school.TestData.student;
import static school.TestData.studentOnBus;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import school.facilities.Classroom;

class StudentTest {

    @Test
    void eachSubclassReportsItsLevel() {
        Student primary = new PrimaryStudent("S1", "Ann", "A", "", money("0"));
        Student secondary = new HigherSecondaryStudent("S2", "Ben", "B", "", money("0"));

        assertTrue(primary.getDetails().contains("Level: Primary"));
        assertTrue(secondary.getDetails().contains("Level: Higher Secondary"));
    }

    @Test
    void paymentsReduceTheRemainingFees() {
        Student student = student("S1");

        student.payFees(money("400"));
        student.payFees(money("100.50"));

        assertEquals(money("500.50"), student.getPaidFees());
        assertEquals(money("499.50"), student.getRemainingFees());
        assertEquals(money("1000.00"), student.getTotalFees());
    }

    @Test
    void smallPaymentsReachExactlyZero() {
        Student student = new PrimaryStudent("S1", "Ann", "A", "", money("0.30"));
        for (int i = 0; i < 3; i++) {
            student.payFees(money("0.10"));
        }
        assertEquals(money("0.00"), student.getRemainingFees());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-5", "1000.01"})
    void rejectedPaymentChangesNothing(String amount) {
        Student student = student("S1");
        assertThrows(IllegalArgumentException.class, () -> student.payFees(money(amount)));
        assertEquals(money("1000.00"), student.getRemainingFees());
    }

    @Test
    void canPayTheWholeBalanceAtOnceButNothingMore() {
        Student student = student("S1");
        student.payFees(money("1000"));
        assertEquals(money("0.00"), student.getRemainingFees());
        assertThrows(IllegalArgumentException.class, () -> student.payFees(money("0.01")));
    }

    @Test
    void addingAClassroomLinksBothSidesOnce() {
        Student student = student("S1");
        Classroom classroom = new Classroom("C1", "One", "");

        student.addClassroom(classroom);
        student.addClassroom(classroom);

        assertEquals(List.of(classroom), student.getClassrooms());
        assertEquals(List.of(student), classroom.getStudents());
        assertTrue(student.getDetails().contains("Classrooms: C1"));
    }

    @Test
    void detailsShowTheBusOnlyWhenThereIsOne() {
        assertFalse(student("S1").usesBus());
        assertTrue(student("S1").getDetails().contains("Bus ID: None"));
        assertTrue(studentOnBus("S1", "B1").getDetails().contains("Bus ID: B1"));
    }

    @Test
    void rejectsInvalidData() {
        assertThrows(IllegalArgumentException.class,
                () -> new PrimaryStudent(" ", "Ann", "A", "", money("0")));
        assertThrows(IllegalArgumentException.class,
                () -> new PrimaryStudent("S1", "", "A", "", money("0")));
        assertThrows(IllegalArgumentException.class,
                () -> new PrimaryStudent("S1", "Ann", null, "", money("0")));
        assertThrows(IllegalArgumentException.class,
                () -> new PrimaryStudent("S1", "Ann", "A", "", money("-1")));
    }

    @Test
    void classroomListCannotBeChangedFromOutside() {
        Student student = student("S1");
        assertThrows(UnsupportedOperationException.class,
                () -> student.getClassrooms().add(new Classroom("C1", "One", "")));
    }
}
