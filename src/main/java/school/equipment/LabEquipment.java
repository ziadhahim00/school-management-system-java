package school.equipment;

import java.math.BigDecimal;

import school.util.Validator;

/** Equipment used in a laboratory. */
public class LabEquipment extends Equipment {

    private final String equipmentName;
    private final int equipmentCount;

    public LabEquipment(String equipmentId, BigDecimal cost, String equipmentName, int equipmentCount) {
        super(equipmentId, cost);
        this.equipmentName = Validator.requireText(equipmentName, "Equipment name");
        this.equipmentCount = Validator.requireNotNegative(equipmentCount, "Equipment count");
    }

    @Override
    public String getDetails() {
        return String.join(System.lineSeparator(),
                "Lab Equipment ID: " + getEquipmentId(),
                "Name: " + equipmentName,
                "Count: " + equipmentCount,
                "Cost: $" + getCost(),
                "Repairs: " + getRepairCount());
    }
}
