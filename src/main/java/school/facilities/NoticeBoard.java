package school.facilities;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import school.people.Student;
import school.util.Validator;

/** The school notice board. Notices are kept in the order they were added. */
public class NoticeBoard {

    private final String inchargeName;
    private final List<String> notices = new ArrayList<>();
    private final List<Student> students = new ArrayList<>();

    public NoticeBoard(String inchargeName) {
        this.inchargeName = Validator.requireText(inchargeName, "In-charge name");
    }

    public void addNotice(String content) {
        notices.add(Validator.requireText(content, "Notice content"));
    }

    public void addStudent(Student student) {
        if (!students.contains(student)) {
            students.add(student);
        }
    }

    public String getDetails() {
        List<String> lines = new ArrayList<>();
        lines.add("Notice Board In-charge: " + inchargeName);
        lines.add("News and Events:");
        if (notices.isEmpty()) {
            lines.add("No news or events to display.");
        }
        for (String notice : notices) {
            lines.add("- " + notice);
        }
        return String.join(System.lineSeparator(), lines);
    }

    public List<String> getNotices() {
        return Collections.unmodifiableList(notices);
    }

    public List<Student> getStudents() {
        return Collections.unmodifiableList(students);
    }
}
