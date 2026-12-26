package school.facilities;

import java.time.LocalDate;
import java.time.LocalTime;

import school.util.Validator;

/** One event in the auditorium and the seats taken for it. Created and changed only by {@link Auditorium}. */
public class AuditoriumBooking {

    private final String eventName;
    private final LocalDate eventDate;
    private final LocalTime eventTime;
    private int seatsOccupied;

    AuditoriumBooking(String eventName, LocalDate eventDate, LocalTime eventTime) {
        this.eventName = Validator.requireText(eventName, "Event name");
        this.eventDate = eventDate;
        this.eventTime = eventTime;
    }

    void addSeats(int seats) {
        seatsOccupied += seats;
    }

    boolean isAt(LocalDate date, LocalTime time) {
        return eventDate.equals(date) && eventTime.equals(time);
    }

    public String getEventName() {
        return eventName;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public LocalTime getEventTime() {
        return eventTime;
    }

    public int getSeatsOccupied() {
        return seatsOccupied;
    }
}
