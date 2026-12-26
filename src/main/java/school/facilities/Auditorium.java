package school.facilities;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import school.core.SchoolManagement;
import school.util.Validator;

/**
 * The school auditorium. It hosts one event per date and start time,
 * and every event can use all of the seats.
 */
public class Auditorium {

    private final int totalSeats;
    private final List<AuditoriumBooking> bookings = new ArrayList<>();
    private final List<SchoolManagement> schools = new ArrayList<>();

    public Auditorium(int totalSeats) {
        this.totalSeats = Validator.requirePositive(totalSeats, "Number of seats");
    }

    /**
     * Books seats for an event. Booking the same event at the same date and time again adds seats to it.
     *
     * @return the new or updated booking
     * @throws IllegalArgumentException if another event has that date and time, or too few seats are free
     */
    public AuditoriumBooking book(String eventName, LocalDate date, LocalTime time, int seats) {
        String name = Validator.requireText(eventName, "Event name");
        if (date == null || time == null) {
            throw new IllegalArgumentException("Event date and time are required.");
        }
        Validator.requirePositive(seats, "Number of participants");

        AuditoriumBooking booking = findBooking(date, time);
        if (booking != null && !booking.getEventName().equalsIgnoreCase(name)) {
            throw new IllegalArgumentException("The auditorium is already booked for \"" + booking.getEventName()
                    + "\" on " + date + " at " + time + ".");
        }
        int available = booking == null ? totalSeats : getAvailableSeats(booking);
        if (seats > available) {
            throw new IllegalArgumentException(
                    "Not enough seats: " + seats + " requested, " + available + " available.");
        }

        if (booking == null) {
            booking = new AuditoriumBooking(name, date, time);
            bookings.add(booking);
        }
        booking.addSeats(seats);
        return booking;
    }

    private AuditoriumBooking findBooking(LocalDate date, LocalTime time) {
        return bookings.stream().filter(booking -> booking.isAt(date, time)).findFirst().orElse(null);
    }

    public int getAvailableSeats(AuditoriumBooking booking) {
        return totalSeats - booking.getSeatsOccupied();
    }

    public String getEventDetails() {
        if (bookings.isEmpty()) {
            return "No event is currently booked.";
        }
        return getBookings().stream()
                .map(booking -> String.join(System.lineSeparator(),
                        "Event Name: " + booking.getEventName(),
                        "Event Date: " + booking.getEventDate(),
                        "Event Time: " + booking.getEventTime(),
                        "Seats Occupied: " + booking.getSeatsOccupied() + "/" + totalSeats))
                .collect(Collectors.joining(System.lineSeparator() + System.lineSeparator()));
    }

    public String getSeatDetails() {
        String total = "Total Seats: " + totalSeats;
        if (bookings.isEmpty()) {
            return total + System.lineSeparator() + "No event is currently booked. All seats are available.";
        }
        return total + System.lineSeparator() + getBookings().stream()
                .map(booking -> booking.getEventName() + " (" + booking.getEventDate() + " " + booking.getEventTime()
                        + "): " + getAvailableSeats(booking) + " seats available")
                .collect(Collectors.joining(System.lineSeparator()));
    }

    public void addSchool(SchoolManagement school) {
        if (!schools.contains(school)) {
            schools.add(school);
        }
    }

    /** The bookings in chronological order. */
    public List<AuditoriumBooking> getBookings() {
        return bookings.stream()
                .sorted(Comparator.comparing(AuditoriumBooking::getEventDate)
                        .thenComparing(AuditoriumBooking::getEventTime))
                .toList();
    }

    public List<SchoolManagement> getSchools() {
        return Collections.unmodifiableList(schools);
    }
}
