package school.facilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static school.TestData.money;
import static school.TestData.student;

import java.util.List;

import org.junit.jupiter.api.Test;

import school.people.Student;

/** Tests for the smaller facility classes: Bus, NoticeBoard, Playground and Lab. */
class FacilitiesTest {

    @Test
    void busShowsItsAreas() {
        Bus bus = new Bus("B1", "E1", "1234 ABC", 30);
        assertTrue(bus.getDetails().contains("Areas Visited: No areas added."));

        bus.addArea("North Side");
        bus.addArea("Center");

        assertEquals(List.of("North Side", "Center"), bus.getAreas());
        assertTrue(bus.getDetails().contains("Areas Visited: North Side, Center"));
    }

    @Test
    void busRejectsInvalidData() {
        assertThrows(IllegalArgumentException.class, () -> new Bus("", "E1", "1", 30));
        assertThrows(IllegalArgumentException.class, () -> new Bus("B1", "", "1", 30));
        assertThrows(IllegalArgumentException.class, () -> new Bus("B1", "E1", "", 30));
        assertThrows(IllegalArgumentException.class, () -> new Bus("B1", "E1", "1", 0));
        assertThrows(IllegalArgumentException.class, () -> new Bus("B1", "E1", "1", 30).addArea(" "));
    }

    @Test
    void noticesAreStoredInOrder() {
        NoticeBoard board = new NoticeBoard("Sara");
        assertTrue(board.getDetails().contains("No news or events to display."));

        board.addNotice("Exams start Sunday");
        board.addNotice("Trip on Monday");

        assertEquals(List.of("Exams start Sunday", "Trip on Monday"), board.getNotices());
        assertTrue(board.getDetails().contains("In-charge: Sara"));
        assertTrue(board.getDetails().contains("- Trip on Monday"));
        assertFalse(board.getDetails().contains("No news"));
    }

    @Test
    void emptyNoticeIsRejected() {
        NoticeBoard board = new NoticeBoard("Sara");
        assertThrows(IllegalArgumentException.class, () -> board.addNotice("  "));
        assertTrue(board.getNotices().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> new NoticeBoard(""));
    }

    @Test
    void noticeBoardAndPlaygroundKeepEachStudentOnce() {
        Student student = student("S1");
        NoticeBoard board = new NoticeBoard("Sara");
        Playground playground = new Playground(250.5, "General", false);
        for (int i = 0; i < 2; i++) {
            board.addStudent(student);
            playground.addStudent(student);
        }
        assertEquals(List.of(student), board.getStudents());
        assertEquals(List.of(student), playground.getStudents());
    }

    @Test
    void playgroundOccupancyCanChange() {
        Playground playground = new Playground(250.5, "General", false);
        assertFalse(playground.isOccupied());
        assertTrue(playground.getDetails().contains("Is Occupied: No"));
        playground.setOccupied(true);
        assertTrue(playground.isOccupied());
        assertTrue(playground.getDetails().contains("Is Occupied: Yes"));
        assertTrue(playground.getDetails().contains("Playground Area: 250.5"));
        assertThrows(IllegalArgumentException.class, () -> new Playground(-1, "General", false));
    }

    @Test
    void labRecordsOccupancyAndFines() {
        Lab lab = new Lab("L1", "T1", "Physics", "EQ1");
        assertFalse(lab.isOccupied());
        assertTrue(lab.getDetails().contains("Is Occupied: No"));

        lab.setOccupied(true);
        lab.payFine(money("50"));
        lab.payFine(money("25.50"));

        assertTrue(lab.isOccupied());
        assertEquals(money("75.50"), lab.getTotalFines());
        assertTrue(lab.getDetails().contains("Is Occupied: Yes"));
        assertTrue(lab.getDetails().contains("Fines Collected: $75.50"));
        assertThrows(IllegalArgumentException.class, () -> lab.payFine(money("0")));
        assertThrows(IllegalArgumentException.class, () -> new Lab("", "T1", "Physics", "EQ1"));
    }
}
