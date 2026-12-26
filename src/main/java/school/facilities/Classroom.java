package school.facilities;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import school.people.Student;
import school.people.Teacher;
import school.util.Validator;

/** A classroom with its enrolled students and, once assigned, its teacher. */
public class Classroom {

    private final String classId;
    private final String className;
    private final String equipmentId;
    private Teacher teacher;
    private final List<Student> students = new ArrayList<>();

    /** @param equipmentId the ID of the classroom's equipment, or an empty string when there is none */
    public Classroom(String classId, String className, String equipmentId) {
        this.classId = Validator.requireText(classId, "Class ID");
        this.className = Validator.requireText(className, "Class name");
        this.equipmentId = Validator.optionalText(equipmentId);
    }

    /** Links the classroom and the student in both directions. Linking twice has no effect. */
    public void addStudent(Student student) {
        if (!students.contains(student)) {
            students.add(student);
            student.addClassroom(this);
        }
    }

    /** Sets the teacher, replacing the current one, and updates the teachers involved. */
    public void assignTeacher(Teacher newTeacher) {
        if (teacher == newTeacher) {
            return;
        }
        removeTeacher();
        teacher = newTeacher;
        newTeacher.addClassroom(this);
    }

    public void removeTeacher() {
        if (teacher != null) {
            Teacher previous = teacher;
            teacher = null;
            previous.removeClassroom(this);
        }
    }

    public String getDetails() {
        String studentList = students.stream()
                .map(student -> student.getStudentName() + " (" + student.getStudentId() + ")")
                .collect(Collectors.joining(", "));
        return String.join(System.lineSeparator(),
                "Class ID: " + classId,
                "Class Name: " + className,
                "Equipment ID: " + (equipmentId.isEmpty() ? "None" : equipmentId),
                "Teacher: " + (teacher == null
                        ? "Not assigned"
                        : teacher.getEmployeeName() + " (" + teacher.getEmployeeId() + ")"),
                "Student Count: " + getStudentCount(),
                "Students: " + (studentList.isEmpty() ? "None" : studentList));
    }

    public String getClassId() {
        return classId;
    }

    /** The assigned teacher, or {@code null} when the classroom has none. */
    public Teacher getTeacher() {
        return teacher;
    }

    public int getStudentCount() {
        return students.size();
    }

    public List<Student> getStudents() {
        return Collections.unmodifiableList(students);
    }
}
