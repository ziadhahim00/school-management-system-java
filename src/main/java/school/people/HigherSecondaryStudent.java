package school.people;

import java.math.BigDecimal;

/** A student at the higher secondary level. */
public class HigherSecondaryStudent extends Student {

    public HigherSecondaryStudent(String studentId, String studentName, String section, String busId, BigDecimal totalFees) {
        super(studentId, studentName, section, busId, totalFees);
    }

    @Override
    public String getLevel() {
        return "Higher Secondary";
    }
}
