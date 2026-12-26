package school.people;

import java.math.BigDecimal;

import school.util.Validator;

/** A non-teaching employee, such as a driver or a librarian. */
public class SupportStaff extends Employee {

    private final String designation;

    public SupportStaff(String employeeId, String employeeName, BigDecimal salary, String departmentId,
                        String designation) {
        super(employeeId, employeeName, salary, departmentId);
        this.designation = Validator.requireText(designation, "Designation");
    }

    @Override
    public String getDetails() {
        return String.join(System.lineSeparator(),
                "Support Staff ID: " + getEmployeeId(),
                getCommonDetails(),
                "Designation: " + designation);
    }
}
