package school;

import java.math.BigDecimal;

import school.core.SchoolManagement;
import school.people.PrimaryStudent;
import school.people.Student;
import school.people.SupportStaff;
import school.people.Teacher;

/** Small factory methods shared by the tests. */
public final class TestData {

    private TestData() {
    }

    public static BigDecimal money(String amount) {
        return new BigDecimal(amount);
    }

    public static SchoolManagement school() {
        return new SchoolManagement("Test School", "1 Main Street", "011 555 0100", "English");
    }

    public static Student student(String id) {
        return studentOnBus(id, "");
    }

    public static Student studentOnBus(String id, String busId) {
        return new PrimaryStudent(id, "Student " + id, "A", busId, money("1000"));
    }

    public static Teacher teacher(String id) {
        return new Teacher(id, "Teacher " + id, money("5000"), "D1", "Math");
    }

    public static SupportStaff staff(String id) {
        return new SupportStaff(id, "Staff " + id, money("3000"), "D1", "Driver");
    }
}
