package school.people;

import java.math.BigDecimal;

import school.util.Validator;

/** Data and behaviour shared by every employee of the school. */
public abstract class Employee {

    private final String employeeId;
    private final String employeeName;
    private final BigDecimal salary;
    private final String departmentId;
    private boolean checkedIn;
    private BigDecimal totalSalaryReceived = BigDecimal.ZERO.setScale(2);

    protected Employee(String employeeId, String employeeName, BigDecimal salary, String departmentId) {
        this.employeeId = Validator.requireText(employeeId, "Employee ID");
        this.employeeName = Validator.requireText(employeeName, "Employee name");
        this.salary = Validator.requirePositiveMoney(salary, "Salary");
        this.departmentId = Validator.requireText(departmentId, "Department ID");
    }

    public abstract String getDetails();

    /** The lines that every employee type has in common, for use in {@link #getDetails()}. */
    protected String getCommonDetails() {
        return String.join(System.lineSeparator(),
                "Name: " + employeeName,
                "Salary: $" + salary,
                "Total Salary Received: $" + totalSalaryReceived,
                "Department ID: " + departmentId,
                "Checked In: " + (checkedIn ? "Yes" : "No"));
    }

    public void checkIn() {
        checkedIn = true;
    }

    /** Records one salary payment. */
    public void receiveSalary() {
        totalSalaryReceived = totalSalaryReceived.add(salary);
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public boolean isCheckedIn() {
        return checkedIn;
    }

    public BigDecimal getTotalSalaryReceived() {
        return totalSalaryReceived;
    }
}
