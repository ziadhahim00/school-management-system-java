package school.facilities;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import school.people.Student;
import school.util.Validator;

/** A playground and the students using it. */
public class Playground {

    private final double area;
    private final String classId;
    private boolean occupied;
    private final List<Student> students = new ArrayList<>();

    public Playground(double area, String classId, boolean occupied) {
        this.area = Validator.requirePositive(area, "Playground area");
        this.classId = Validator.requireText(classId, "Class ID");
        this.occupied = occupied;
    }

    public void addStudent(Student student) {
        if (!students.contains(student)) {
            students.add(student);
        }
    }

    public String getDetails() {
        return String.join(System.lineSeparator(),
                "Playground Area: " + area + " sq. meters",
                "Class ID: " + classId,
                "Is Occupied: " + (occupied ? "Yes" : "No"));
    }

    public boolean isOccupied() {
        return occupied;
    }

    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }

    public List<Student> getStudents() {
        return Collections.unmodifiableList(students);
    }
}
