package school.facilities;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import school.util.Validator;

/** A school bus. The students who ride it are found through {@code SchoolManagement}. */
public class Bus {

    private final String busId;
    private final String driverId;
    private final String busNumber;
    private final int capacity;
    private final List<String> areas = new ArrayList<>();

    public Bus(String busId, String driverId, String busNumber, int capacity) {
        this.busId = Validator.requireText(busId, "Bus ID");
        this.driverId = Validator.requireText(driverId, "Driver ID");
        this.busNumber = Validator.requireText(busNumber, "Bus number");
        this.capacity = Validator.requirePositive(capacity, "Capacity");
    }

    public void addArea(String area) {
        areas.add(Validator.requireText(area, "Area"));
    }

    public String getDetails() {
        return String.join(System.lineSeparator(),
                "Bus ID: " + busId,
                "Driver ID: " + driverId,
                "Bus Number: " + busNumber,
                "Capacity: " + capacity,
                "Areas Visited: " + (areas.isEmpty() ? "No areas added." : String.join(", ", areas)));
    }

    public String getBusId() {
        return busId;
    }

    public String getBusNumber() {
        return busNumber;
    }

    public int getCapacity() {
        return capacity;
    }

    public List<String> getAreas() {
        return Collections.unmodifiableList(areas);
    }
}
