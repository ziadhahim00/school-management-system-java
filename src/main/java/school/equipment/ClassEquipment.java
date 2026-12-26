package school.equipment;

import java.math.BigDecimal;

import school.util.Validator;

/** The furniture and fittings of a classroom. */
public class ClassEquipment extends Equipment {

    private final String classId;
    private final int benchCount;
    private final int fanCount;
    private final int lightCount;

    public ClassEquipment(String equipmentId, BigDecimal cost, String classId, int benchCount, int fanCount,
                          int lightCount) {
        super(equipmentId, cost);
        this.classId = Validator.requireText(classId, "Class ID");
        this.benchCount = Validator.requireNotNegative(benchCount, "Bench count");
        this.fanCount = Validator.requireNotNegative(fanCount, "Fan count");
        this.lightCount = Validator.requireNotNegative(lightCount, "Light count");
    }

    @Override
    public String getDetails() {
        return String.join(System.lineSeparator(),
                "Class Equipment ID: " + getEquipmentId(),
                "Class ID: " + classId,
                "Benches: " + benchCount,
                "Fans: " + fanCount,
                "Lights: " + lightCount,
                "Cost: $" + getCost(),
                "Repairs: " + getRepairCount());
    }
}
