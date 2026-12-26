package school;

import school.ui.ConsoleInput;
import school.ui.ConsoleMenu;

/** Entry point of the School Management System. */
public class Project {

    public static void main(String[] args) {
        ConsoleInput input = new ConsoleInput(System.in, System.out);
        new ConsoleMenu(input, System.out).run();
    }
}
