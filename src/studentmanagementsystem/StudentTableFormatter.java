package studentmanagementsystem;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Builds the fixed-width text table shown in {@link ViewStudent}.
 * Kept separate from the Swing form so the layout can be unit tested.
 */
public final class StudentTableFormatter {

    /** Matches students.reg_no VARCHAR(20) so the longest number still lines up. */
    static final int REG_NO_WIDTH = 20;
    static final int NAME_WIDTH = 30;
    static final String ROW_FORMAT = "%-" + REG_NO_WIDTH + "s %-" + NAME_WIDTH + "s %6s %8s %6s%n";

    private final StringBuilder sb = new StringBuilder();
    private int rows = 0;

    public StudentTableFormatter() {
        sb.append(String.format(ROW_FORMAT, "Reg No", "Full Name", "Year", "Semester", "CGPA"));
        sb.append(String.format(ROW_FORMAT, "-".repeat(REG_NO_WIDTH), "-".repeat(NAME_WIDTH), "----", "--------", "----"));
    }

    /** Appends one student row. Null text values are shown as blanks. */
    public StudentTableFormatter addRow(String regNo, String fullName, int year, int semester, BigDecimal cgpa) {
        sb.append(String.format(ROW_FORMAT,
                singleLine(regNo),
                truncate(singleLine(fullName)),
                year,
                semester,
                formatCgpa(cgpa)));
        rows++;
        return this;
    }

    /**
     * Older or manually imported rows may contain tabs or line breaks. Render
     * them as spaces so every student still occupies exactly one table row.
     */
    static String singleLine(String value) {
        return value == null ? "" : value.replaceAll("[\\p{Cc}\\u2028\\u2029]", " ");
    }

    /** Number of student rows added so far (header lines not counted). */
    public int rowCount() {
        return rows;
    }

    /**
     * Returns the table followed by a one-line summary such as "3 students",
     * or a "No students found." line when no rows were added, so an empty
     * result never looks like a blank or broken screen.
     */
    public String toStringWithSummary() {
        String summary = rows == 0 ? "No students found."
                : rows + (rows == 1 ? " student" : " students");
        return sb.toString() + System.lineSeparator() + summary + System.lineSeparator();
    }

    /** Shortens names longer than the column so alignment stays intact. */
    static String truncate(String name) {
        if (name.length() <= NAME_WIDTH) {
            return name;
        }
        int end = NAME_WIDTH - 3;
        // Don't cut between the two halves of a supplementary character, or
        // separate an accent/vowel sign from the letter it belongs to.
        while (end > 0 && (Character.isLowSurrogate(name.charAt(end))
                && Character.isHighSurrogate(name.charAt(end - 1))
                || isMark(name.charAt(end)))) {
            end--;
        }
        return name.substring(0, end) + "...";
    }

    private static boolean isMark(char c) {
        int type = Character.getType(c);
        return type == Character.NON_SPACING_MARK || type == Character.COMBINING_SPACING_MARK
                || type == Character.ENCLOSING_MARK;
    }

    /** Formats CGPA with two decimals; exact for DECIMAL(4,2) values. */
    static String formatCgpa(BigDecimal cgpa) {
        return cgpa == null ? "" : cgpa.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    @Override
    public String toString() {
        return sb.toString();
    }
}
