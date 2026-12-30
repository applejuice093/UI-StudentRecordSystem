package studentmanagementsystem;

/**
 * Pure input-validation helpers used by the Swing forms.
 * Each method returns null when the input is valid, or a user-facing
 * error message otherwise. Keeping this logic out of the forms makes it
 * unit-testable without a GUI or database.
 */
public final class Validation {

    public static final int MIN_YEAR = 1;
    public static final int MAX_YEAR = 5;
    public static final int MIN_SEMESTER = 1;
    public static final int MAX_SEMESTER = 10;
    public static final double MIN_CGPA = 0.0;
    public static final double MAX_CGPA = 10.0;
    public static final int MIN_PASSWORD_LENGTH = 6;
    /** Upper bound so a pasted megabyte of text can't stall PBKDF2 hashing. */
    public static final int MAX_PASSWORD_LENGTH = 128;

    private Validation() {
    }

    public static String validateRegNo(String regNo) {
        if (regNo == null || regNo.isBlank()) {
            return "Registration Number is required.";
        }
        String trimmed = regNo.trim();
        if (!trimmed.matches("[A-Za-z0-9-]{1,20}")) {
            return "Registration Number may only contain letters, digits and '-' (max 20 characters).";
        }
        // "-" or "---" passes the character check but isn't a real number.
        if (!trimmed.matches(".*[A-Za-z0-9].*")) {
            return "Registration Number must contain at least one letter or digit.";
        }
        return null;
    }

    public static String validateFullName(String name) {
        if (name == null || name.isBlank()) {
            return "Full Name is required.";
        }
        if (!name.trim().matches("[\\p{L}\\p{M} .'-]{2,100}")) {
            return "Full Name must be 2-100 characters and contain only letters, spaces, '.', ''' or '-'.";
        }
        // Combining marks (e.g. vowel signs in Hindi names) must follow a letter.
        if (!name.strip().matches("\\p{L}.*") || name.matches(".*[ .'-]\\p{M}.*")) {
            return "Full Name must start with a letter, and accent marks must follow a letter.";
        }
        // Punctuation-only input such as "..", "- -" or "''" is not a name.
        if (!name.matches(".*\\p{L}.*")) {
            return "Full Name must contain at least one letter.";
        }
        return null;
    }

    public static String validateYear(String year) {
        return validateIntRange(year, "Year", MIN_YEAR, MAX_YEAR);
    }

    public static String validateSemester(String semester) {
        return validateIntRange(semester, "Semester", MIN_SEMESTER, MAX_SEMESTER);
    }

    /**
     * Each academic year has two semesters: year 1 -> 1-2, year 2 -> 3-4, ...
     * Call after both fields have passed their individual range checks.
     */
    public static String validateYearSemester(String year, String semester) {
        String error = firstError(validateYear(year), validateSemester(semester));
        if (error != null) {
            return error;
        }
        int y = Integer.parseInt(year.trim());
        int s = Integer.parseInt(semester.trim());
        int first = 2 * y - 1;
        int second = 2 * y;
        if (s != first && s != second) {
            return "Semester " + s + " does not match Year " + y
                    + ". Enter semester " + first + " or " + second + ".";
        }
        return null;
    }

    public static String validateCgpa(String cgpa) {
        if (cgpa == null || cgpa.isBlank()) {
            return "CGPA is required.";
        }
        String trimmed = cgpa.trim();
        // Plain decimals only (max 2 decimal places, matching DECIMAL(4,2)).
        // Double.parseDouble alone would also accept "1e1", "0x1p3", "9.5d" or "NaN".
        if (!trimmed.matches("\\d{1,2}(\\.\\d{1,2})?")) {
            return "CGPA must be a number like 8 or 8.75 (at most 2 decimal places).";
        }
        double value = Double.parseDouble(trimmed);
        if (value < MIN_CGPA || value > MAX_CGPA) {
            return "CGPA must be between " + MIN_CGPA + " and " + MAX_CGPA + ".";
        }
        return null;
    }

    public static String validateUsername(String username) {
        if (username == null || username.isBlank()) {
            return "Username is required.";
        }
        if (!username.trim().matches("[A-Za-z0-9_.]{3,30}")) {
            return "Username must be 3-30 characters: letters, digits, '_' or '.'.";
        }
        return null;
    }

    public static String validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            return "Password is required.";
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            return "Password must be at least " + MIN_PASSWORD_LENGTH + " characters long.";
        }
        if (password.length() > MAX_PASSWORD_LENGTH) {
            return "Password must be at most " + MAX_PASSWORD_LENGTH + " characters long.";
        }
        if (password.isBlank()) {
            return "Password cannot be only spaces.";
        }
        return null;
    }

    /**
     * Trims and upper-cases a registration number so "ra2311" and "RA2311"
     * are stored and searched identically. Returns "" for null.
     */
    public static String normalizeRegNo(String regNo) {
        if (regNo == null) {
            return "";
        }
        // Strip Unicode spaces at both ends, including non-breaking spaces from pasted text.
        String value = regNo.replaceAll("^[\\s\\p{Z}]+|[\\s\\p{Z}]+$", "");
        return value.toUpperCase(java.util.Locale.ROOT);
    }

    /**
     * Collapses runs of whitespace (including tabs) inside a full name to a
     * single space and trims the ends, so "Aniket   Mahto" is stored and
     * listed the same way as "Aniket Mahto". Composes accents (NFC) and
     * converts a typographic apostrophe (as inserted by phone keyboards and
     * word processors) to a plain one. Returns "" for null.
     */
    public static String normalizeFullName(String name) {
        return name == null ? "" : java.text.Normalizer.normalize(name, java.text.Normalizer.Form.NFC)
                .replace('\u2019', '\'')
                // Pasted text often contains non-breaking spaces, which \s does not match.
                .replaceAll("[\\s\\p{Z}]+", " ")
                .trim();
    }

    /**
     * MySQL reports a duplicate primary key or unique value as error 1062.
     * Other integrity errors (missing values, check constraints) must not be
     * reported to the user as a duplicate account or student.
     */
    public static boolean isDuplicateKey(java.sql.SQLException ex) {
        return ex != null && ex.getErrorCode() == 1062;
    }

    /**
     * Returns the first non-null message, or null when every check passed.
     * Lets a form run all its validators and show one error at a time.
     */
    public static String firstError(String... errors) {
        if (errors == null) {
            return null;
        }
        for (String e : errors) {
            if (e != null) {
                return e;
            }
        }
        return null;
    }

    private static String validateIntRange(String raw, String label, int min, int max) {
        if (raw == null || raw.isBlank()) {
            return label + " is required.";
        }
        String trimmed = raw.trim();
        // Integer.parseInt also accepts signs and non-ASCII digits. Require the
        // same plain ASCII digits as CGPA, allowing an optional leading minus so
        // negative values still report an out-of-range error.
        if (!trimmed.matches("-?[0-9]+")) {
            return label + " must be a whole number.";
        }
        int value;
        try {
            value = Integer.parseInt(trimmed);
        } catch (NumberFormatException ex) {
            // Too many digits to fit in an int.
            return label + " must be between " + min + " and " + max + ".";
        }
        if (value < min || value > max) {
            return label + " must be between " + min + " and " + max + ".";
        }
        return null;
    }
}
