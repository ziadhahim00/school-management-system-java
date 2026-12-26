package school.ui;

import java.io.InputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Scanner;
import java.util.function.Function;

import school.util.Validator;

/** Reads validated values from the console. An invalid value is explained and asked for again. */
public class ConsoleInput {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final Scanner scanner;
    private final PrintStream out;

    public ConsoleInput(InputStream in, PrintStream out) {
        this.scanner = new Scanner(in);
        this.out = out;
    }

    /** Thrown when the input ends, for example with Ctrl+D, so that the program can close normally. */
    public static class InputClosedException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    public String readLine(String prompt) {
        out.print(prompt);
        out.flush();
        if (!scanner.hasNextLine()) {
            throw new InputClosedException();
        }
        return scanner.nextLine().trim();
    }

    /** Asks until the parser accepts the line. The parser rejects a line with an {@link IllegalArgumentException}. */
    public <T> T read(String prompt, Function<String, T> parser) {
        while (true) {
            String line = readLine(prompt);
            try {
                return parser.apply(line);
            } catch (IllegalArgumentException e) {
                out.println(e.getMessage() + " Please try again.");
            }
        }
    }

    public String readText(String prompt, String fieldName) {
        return read(prompt, line -> Validator.requireText(line, fieldName));
    }

    public int readInt(String prompt, int min, int max) {
        return read(prompt, line -> {
            int value;
            try {
                value = Integer.parseInt(line);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Enter a valid whole number.");
            }
            if (value < min || value > max) {
                throw new IllegalArgumentException(max == Integer.MAX_VALUE
                        ? "Enter " + min + " or more."
                        : "Enter a number from " + min + " to " + max + ".");
            }
            return value;
        });
    }

    public double readPositiveDouble(String prompt, String fieldName) {
        return read(prompt, line -> Validator.requirePositive(parseDecimal(line).doubleValue(), fieldName));
    }

    /** Reads an amount of zero or more. */
    public BigDecimal readMoney(String prompt, String fieldName) {
        return read(prompt, line -> Validator.requireMoney(parseDecimal(line), fieldName));
    }

    public BigDecimal readPositiveMoney(String prompt, String fieldName) {
        return read(prompt, line -> Validator.requirePositiveMoney(parseDecimal(line), fieldName));
    }

    private static BigDecimal parseDecimal(String line) {
        // A plain format with a length limit keeps out values such as 1e999999999.
        if (!line.matches("-?\\d{1,12}(\\.\\d{1,6})?")) {
            throw new IllegalArgumentException("Enter a number, such as 1500 or 1500.50.");
        }
        return new BigDecimal(line);
    }

    public LocalDate readDate(String prompt) {
        return read(prompt, line -> {
            try {
                return LocalDate.parse(line);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Enter a real date as YYYY-MM-DD, such as 2027-03-15.");
            }
        });
    }

    public LocalTime readTime(String prompt) {
        return read(prompt, line -> {
            try {
                return LocalTime.parse(line, TIME_FORMAT);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Enter a 24-hour time as HH:MM, such as 09:30.");
            }
        });
    }

    public boolean readYesNo(String prompt) {
        return read(prompt, line -> switch (line.toLowerCase(Locale.ROOT)) {
            case "yes", "y" -> true;
            case "no", "n" -> false;
            default -> throw new IllegalArgumentException("Answer yes or no.");
        });
    }
}
