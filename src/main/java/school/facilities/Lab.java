package school.facilities;

import java.math.BigDecimal;

import school.util.Validator;

/** A laboratory. */
public class Lab {

    private final String labId;
    private final String inchargeId;
    private final String labName;
    private final String equipmentId;
    private boolean occupied;
    private BigDecimal totalFines = BigDecimal.ZERO.setScale(2);

    public Lab(String labId, String inchargeId, String labName, String equipmentId) {
        this.labId = Validator.requireText(labId, "Lab ID");
        this.inchargeId = Validator.requireText(inchargeId, "In-charge ID");
        this.labName = Validator.requireText(labName, "Lab name");
        this.equipmentId = Validator.requireText(equipmentId, "Equipment ID");
    }

    /** Records a fine paid for damaged equipment. */
    public void payFine(BigDecimal amount) {
        totalFines = totalFines.add(Validator.requirePositiveMoney(amount, "Fine"));
    }

    public String getDetails() {
        return String.join(System.lineSeparator(),
                "Lab ID: " + labId,
                "Lab Name: " + labName,
                "In-charge ID: " + inchargeId,
                "Equipment ID: " + equipmentId,
                "Is Occupied: " + (occupied ? "Yes" : "No"),
                "Fines Collected: $" + totalFines);
    }

    public boolean isOccupied() {
        return occupied;
    }

    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }

    public BigDecimal getTotalFines() {
        return totalFines;
    }
}
