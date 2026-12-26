package school.equipment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static school.TestData.money;

import java.util.List;

import org.junit.jupiter.api.Test;

import school.facilities.Lab;

class EquipmentTest {

    @Test
    void detailsDependOnTheEquipmentType() {
        Equipment microscope = new LabEquipment("EQ1", money("1200"), "Microscope", 5);
        Equipment furniture = new ClassEquipment("EQ2", money("900"), "C1", 20, 2, 6);

        assertTrue(microscope.getDetails().contains("Name: Microscope"));
        assertTrue(microscope.getDetails().contains("Count: 5"));
        assertTrue(furniture.getDetails().contains("Class ID: C1"));
        assertTrue(furniture.getDetails().contains("Benches: 20"));
        assertTrue(furniture.getDetails().contains("Cost: $900.00"));
    }

    @Test
    void repairsAreCountedAndAPurchaseStartsAgain() {
        Equipment equipment = new LabEquipment("EQ1", money("1200"), "Microscope", 5);
        equipment.repair();
        equipment.repair();
        assertEquals(2, equipment.getRepairCount());
        assertTrue(equipment.getDetails().contains("Repairs: 2"));

        equipment.purchase("EQ9", money("1500"));

        assertEquals("EQ9", equipment.getEquipmentId());
        assertEquals(money("1500.00"), equipment.getCost());
        assertEquals(0, equipment.getRepairCount());
    }

    @Test
    void rejectedPurchaseChangesNothing() {
        Equipment equipment = new LabEquipment("EQ1", money("1200"), "Microscope", 5);
        assertThrows(IllegalArgumentException.class, () -> equipment.purchase("EQ9", money("-1")));
        assertThrows(IllegalArgumentException.class, () -> equipment.purchase("", money("10")));
        assertEquals("EQ1", equipment.getEquipmentId());
        assertEquals(money("1200.00"), equipment.getCost());
    }

    @Test
    void rejectsNegativeCounts() {
        assertThrows(IllegalArgumentException.class,
                () -> new LabEquipment("EQ1", money("1"), "Microscope", -1));
        assertThrows(IllegalArgumentException.class,
                () -> new ClassEquipment("EQ1", money("1"), "C1", 1, -1, 1));
    }

    @Test
    void keepsEachLabOnce() {
        Equipment equipment = new LabEquipment("EQ1", money("1200"), "Microscope", 5);
        Lab lab = new Lab("L1", "T1", "Physics", "EQ1");
        equipment.addLab(lab);
        equipment.addLab(lab);
        assertEquals(List.of(lab), equipment.getLabs());
    }
}
