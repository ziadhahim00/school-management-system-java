package school.people;

import java.math.BigDecimal;

/** A student at the primary level. */
public class PrimaryStudent extends Student {

    public PrimaryStudent(String studentId, String studentName, String section, String busId, BigDecimal totalFees) {
        super(studentId, studentName, section, busId, totalFees);
    }

    @Override
    public String getLevel() {
        return "Primary";
    }
}
