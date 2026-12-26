package school.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import school.people.Employee;
import school.util.Validator;

/** A department and the employees who belong to it. */
public class Department {

    private final String departmentId;
    private final String departmentName;
    private final String inchargeName;
    private final List<Employee> members = new ArrayList<>();

    public Department(String departmentId, String departmentName, String inchargeName) {
        this.departmentId = Validator.requireText(departmentId, "Department ID");
        this.departmentName = Validator.requireText(departmentName, "Department name");
        this.inchargeName = Validator.requireText(inchargeName, "In-charge name");
    }

    /** Called by {@link SchoolManagement} so that membership always matches the registered employees. */
    void addMember(Employee employee) {
        members.add(employee);
    }

    public String getDetails() {
        String memberNames = members.stream().map(Employee::getEmployeeName).collect(Collectors.joining(", "));
        return String.join(System.lineSeparator(),
                "Department ID: " + departmentId,
                "Department Name: " + departmentName,
                "In-charge: " + inchargeName,
                "Members: " + (memberNames.isEmpty() ? "None" : memberNames));
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public String getInchargeName() {
        return inchargeName;
    }

    public List<Employee> getMembers() {
        return Collections.unmodifiableList(members);
    }
}
