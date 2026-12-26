package school.equipment;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import school.facilities.Lab;
import school.util.Validator;

/** Data and behaviour shared by all school equipment. */
public abstract class Equipment {

    private String equipmentId;
    private BigDecimal cost;
    private int repairCount;
    private final List<Lab> labs = new ArrayList<>();

    protected Equipment(String equipmentId, BigDecimal cost) {
        purchase(equipmentId, cost);
    }

    public abstract String getDetails();

    /** Records the purchase of a replacement: the ID and cost change and the repair count starts again. */
    public final void purchase(String newEquipmentId, BigDecimal newCost) {
        String validId = Validator.requireText(newEquipmentId, "Equipment ID");
        cost = Validator.requireMoney(newCost, "Cost");
        equipmentId = validId;
        repairCount = 0;
    }

    /** Records one repair. */
    public void repair() {
        repairCount++;
    }

    public void addLab(Lab lab) {
        if (!labs.contains(lab)) {
            labs.add(lab);
        }
    }

    public String getEquipmentId() {
        return equipmentId;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public int getRepairCount() {
        return repairCount;
    }

    public List<Lab> getLabs() {
        return Collections.unmodifiableList(labs);
    }
}
