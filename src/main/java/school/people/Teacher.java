package school.people;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import school.facilities.Classroom;
import school.util.Validator;

/** An employee who teaches a subject to the students of the assigned classrooms. */
public class Teacher extends Employee {

    private final String subject;
    private final List<Classroom> classrooms = new ArrayList<>();

    public Teacher(String employeeId, String employeeName, BigDecimal salary, String departmentId, String subject) {
        super(employeeId, employeeName, salary, departmentId);
        this.subject = Validator.requireText(subject, "Subject");
    }

    /** Links the teacher and the classroom in both directions. */
    public void addClassroom(Classroom classroom) {
        if (!classrooms.contains(classroom)) {
            classrooms.add(classroom);
            classroom.assignTeacher(this);
        }
    }

    /** Removes the link in both directions. */
    public void removeClassroom(Classroom classroom) {
        if (classrooms.remove(classroom) && classroom.getTeacher() == this) {
            classroom.removeTeacher();
        }
    }

    /** The students in all of the teacher's classrooms, each listed once. */
    public List<Student> getStudents() {
        return classrooms.stream()
                .flatMap(classroom -> classroom.getStudents().stream())
                .distinct()
                .toList();
    }

    @Override
    public String getDetails() {
        String classroomIds = classrooms.stream().map(Classroom::getClassId).collect(Collectors.joining(", "));
        return String.join(System.lineSeparator(),
                "Teacher ID: " + getEmployeeId(),
                getCommonDetails(),
                "Subject: " + subject,
                "Classrooms: " + (classroomIds.isEmpty() ? "None" : classroomIds),
                "Students Taught: " + getStudents().size());
    }

    public List<Classroom> getClassrooms() {
        return Collections.unmodifiableList(classrooms);
    }
}
