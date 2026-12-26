package school.facilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import school.TestData;
import school.core.SchoolManagement;

class AuditoriumTest {

    private static final LocalDate DAY = LocalDate.of(2027, 3, 15);
    private static final LocalTime TEN = LocalTime.of(10, 0);

    private Auditorium auditorium;

    @BeforeEach
    void createAuditorium() {
        auditorium = new Auditorium(100);
    }

    @Test
    void startsWithoutBookings() {
        assertEquals("No event is currently booked.", auditorium.getEventDetails());
        assertTrue(auditorium.getSeatDetails().contains("Total Seats: 100"));
        assertTrue(auditorium.getSeatDetails().contains("All seats are available."));
    }

    @Test
    void aSecondEventKeepsTheFirstAndHasItsOwnSeats() {
        AuditoriumBooking play = auditorium.book("Play", DAY, TEN, 100);
        AuditoriumBooking talk = auditorium.book("Talk", DAY.plusDays(1), TEN, 40);

        assertEquals(0, auditorium.getAvailableSeats(play));
        assertEquals(60, auditorium.getAvailableSeats(talk));
        assertTrue(auditorium.getEventDetails().contains("Event Name: Play"));
        assertTrue(auditorium.getEventDetails().contains("Seats Occupied: 40/100"));
        assertTrue(auditorium.getSeatDetails().contains("Talk (2027-03-16 10:00): 60 seats available"));
    }

    @Test
    void anotherEventCannotTakeTheSameDateAndTime() {
        auditorium.book("Play", DAY, TEN, 10);

        Exception error = assertThrows(IllegalArgumentException.class, () -> auditorium.book("Talk", DAY, TEN, 10));

        assertTrue(error.getMessage().contains("already booked for \"Play\""));
        assertEquals(1, auditorium.getBookings().size());
    }

    @Test
    void theSameDayAtAnotherTimeIsFree() {
        auditorium.book("Play", DAY, TEN, 10);
        auditorium.book("Talk", DAY, TEN.plusHours(3), 10);
        assertEquals(2, auditorium.getBookings().size());
    }

    @Test
    void bookingTheSameEventAgainAddsSeats() {
        auditorium.book("Play", DAY, TEN, 60);
        AuditoriumBooking booking = auditorium.book(" play ", DAY, TEN, 40);

        assertEquals(1, auditorium.getBookings().size());
        assertEquals(100, booking.getSeatsOccupied());
        assertThrows(IllegalArgumentException.class, () -> auditorium.book("Play", DAY, TEN, 1));
        assertEquals(100, booking.getSeatsOccupied());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 101, Integer.MAX_VALUE})
    void rejectsAnInvalidNumberOfSeats(int seats) {
        assertThrows(IllegalArgumentException.class, () -> auditorium.book("Play", DAY, TEN, seats));
        assertTrue(auditorium.getBookings().isEmpty());
    }

    @Test
    void aHugeRequestCannotOverflowAnExistingBooking() {
        AuditoriumBooking booking = auditorium.book("Play", DAY, TEN, 1);
        assertThrows(IllegalArgumentException.class,
                () -> auditorium.book("Play", DAY, TEN, Integer.MAX_VALUE));
        assertEquals(1, booking.getSeatsOccupied());
    }

    @Test
    void rejectsMissingValues() {
        assertThrows(IllegalArgumentException.class, () -> auditorium.book(" ", DAY, TEN, 1));
        assertThrows(IllegalArgumentException.class, () -> auditorium.book("Play", null, TEN, 1));
        assertThrows(IllegalArgumentException.class, () -> auditorium.book("Play", DAY, null, 1));
        assertThrows(IllegalArgumentException.class, () -> new Auditorium(0));
    }

    @Test
    void bookingsAreListedInDateOrder() {
        auditorium.book("Third", DAY.plusDays(1), TEN, 1);
        auditorium.book("Second", DAY, TEN.plusHours(1), 1);
        auditorium.book("First", DAY, TEN, 1);

        assertEquals(List.of("First", "Second", "Third"),
                auditorium.getBookings().stream().map(AuditoriumBooking::getEventName).toList());
    }

    @Test
    void remembersEachSchoolOnce() {
        SchoolManagement school = TestData.school();
        auditorium.addSchool(school);
        auditorium.addSchool(school);
        assertEquals(List.of(school), auditorium.getSchools());
    }
}
