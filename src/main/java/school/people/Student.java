package school.people;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import school.facilities.Classroom;
import school.util.Validator;

/** A student. The concrete subclasses define the school level. */
public abstract class Student {

    private final String studentId;
    private final String studentName;
    private final String section;
    private final String busId;
    private final BigDecimal totalFees;
    private BigDecimal paidFees = BigDecimal.ZERO.setScale(2);
    private final List<Classroom> classrooms = new ArrayList<>();

    /** @param busId the bus the student rides, or an empty string when the student does not use one */
    protected Student(String studentId, String studentName, String section, String busId, BigDecimal totalFees) {
        this.studentId = Validator.requireText(studentId, "Student ID");
        this.studentName = Validator.requireText(studentName, "Student name");
        this.section = Validator.requireText(section, "Section");
        this.busId = Validator.optionalText(busId);
        this.totalFees = Validator.requireMoney(totalFees, "Total fees");
    }

    /** The school level, for example "Primary". */
    public abstract String getLevel();

    /** Records a payment. The amount must be positive and no larger than the remaining fees. */
    public void payFees(BigDecimal amount) {
        BigDecimal payment = Validator.requirePositiveMoney(amount, "Payment");
        if (payment.compareTo(getRemainingFees()) > 0) {
            throw new IllegalArgumentException(
                    "Payment of $" + payment + " is more than the remaining fees of $" + getRemainingFees() + ".");
        }
        paidFees = paidFees.add(payment);
    }

    /** Links the student and the classroom in both directions. Linking twice has no effect. */
    public void addClassroom(Classroom classroom) {
        if (!classrooms.contains(classroom)) {
            classrooms.add(classroom);
            classroom.addStudent(this);
        }
    }

    public String getDetails() {
        String classroomIds = classrooms.stream().map(Classroom::getClassId).collect(Collectors.joining(", "));
        return String.join(System.lineSeparator(),
                "Student ID: " + studentId,
                "Name: " + studentName,
                "Level: " + getLevel(),
                "Section: " + section,
                "Classrooms: " + (classroomIds.isEmpty() ? "None" : classroomIds),
                "Bus ID: " + (usesBus() ? busId : "None"),
                "Total Fees: $" + totalFees,
                "Paid: $" + paidFees,
                "Remaining: $" + getRemainingFees());
    }

    public String getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getBusId() {
        return busId;
    }

    public boolean usesBus() {
        return !busId.isEmpty();
    }

    public BigDecimal getTotalFees() {
        return totalFees;
    }

    public BigDecimal getPaidFees() {
        return paidFees;
    }

    public BigDecimal getRemainingFees() {
        return totalFees.subtract(paidFees);
    }

    public List<Classroom> getClassrooms() {
        return Collections.unmodifiableList(classrooms);
    }
}
