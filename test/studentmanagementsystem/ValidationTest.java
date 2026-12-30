package studentmanagementsystem;

/**
 * Dependency-free tests for {@link Validation}. Run with `make test`.
 */
public class ValidationTest {

    private static int failures = 0;
    private static int passed = 0;

    private static void expectValid(String what, String result) {
        if (result == null) { passed++; } else { failures++; System.err.println("FAIL (expected valid): " + what + " -> " + result); }
    }

    private static void expectInvalid(String what, String result) {
        if (result != null) { passed++; } else { failures++; System.err.println("FAIL (expected invalid): " + what); }
    }

    private static void expectEqual(String what, String expected, String actual) {
        if (expected.equals(actual)) { passed++; } else { failures++; System.err.println("FAIL: " + what + " -> expected '" + expected + "' but got '" + actual + "'"); }
    }

    public static void main(String[] args) {
        expectValid("regNo RA2311", Validation.validateRegNo("RA2311"));
        expectValid("regNo with dash", Validation.validateRegNo("21-CS-007"));
        expectInvalid("regNo empty", Validation.validateRegNo(" "));
        expectInvalid("regNo null", Validation.validateRegNo(null));
        expectInvalid("regNo symbols", Validation.validateRegNo("RA'; DROP"));
        expectInvalid("regNo too long", Validation.validateRegNo("A".repeat(21)));
        expectInvalid("regNo only dashes", Validation.validateRegNo("---"));
        expectInvalid("regNo single dash", Validation.validateRegNo("-"));
        expectValid("regNo single digit", Validation.validateRegNo("7"));

        expectValid("name", Validation.validateFullName("Aniket Mahto"));
        expectValid("name apostrophe", Validation.validateFullName("D'Souza"));
        expectInvalid("name digits", Validation.validateFullName("R2D2"));
        expectInvalid("name 1 char", Validation.validateFullName("A"));
        expectValid("firstError none", Validation.firstError(null, null));
        expectValid("firstError empty", Validation.firstError());
        expectEqual("firstError picks first", "a", Validation.firstError(null, "a", "b"));
        expectInvalid("name only dots", Validation.validateFullName(".."));
        expectInvalid("name only punctuation", Validation.validateFullName("- '"));
        expectValid("name with accents", Validation.validateFullName("Jos\u00e9 N\u00fa\u00f1ez"));
        expectValid("name initials", Validation.validateFullName("A. K."));

        expectValid("year 1", Validation.validateYear("1"));
        expectValid("year 5", Validation.validateYear("5"));
        expectInvalid("year 0", Validation.validateYear("0"));
        expectInvalid("year 6", Validation.validateYear("6"));
        expectInvalid("year text", Validation.validateYear("two"));

        expectValid("sem 8", Validation.validateSemester(" 8 "));
        expectInvalid("sem 11", Validation.validateSemester("11"));
        expectInvalid("sem decimal", Validation.validateSemester("2.5"));

        expectValid("cgpa 0", Validation.validateCgpa("0"));
        expectValid("cgpa 9.75", Validation.validateCgpa("9.75"));
        expectValid("cgpa 10", Validation.validateCgpa("10"));
        expectInvalid("cgpa 10.1", Validation.validateCgpa("10.1"));
        expectInvalid("cgpa negative", Validation.validateCgpa("-1"));
        expectInvalid("cgpa NaN", Validation.validateCgpa("NaN"));
        expectInvalid("cgpa text", Validation.validateCgpa("abc"));
        expectInvalid("cgpa exponent", Validation.validateCgpa("1e0"));
        expectInvalid("cgpa hex float", Validation.validateCgpa("0x1p3"));
        expectInvalid("cgpa double suffix", Validation.validateCgpa("9.5d"));
        expectInvalid("cgpa 3 decimals", Validation.validateCgpa("9.755"));
        expectValid("cgpa padded", Validation.validateCgpa(" 7.5 "));

        expectValid("username", Validation.validateUsername("aniket_12"));
        expectInvalid("username short", Validation.validateUsername("ab"));
        expectInvalid("username space", Validation.validateUsername("a b c"));
        expectValid("password", Validation.validatePassword("secret1"));
        expectInvalid("password short", Validation.validatePassword("12345"));
        expectInvalid("password empty", Validation.validatePassword(""));
        expectInvalid("password only spaces", Validation.validatePassword("        "));
        expectInvalid("password too long", Validation.validatePassword("x".repeat(129)));
        expectValid("password max length", Validation.validatePassword("x".repeat(128)));
        expectValid("password with inner space", Validation.validatePassword("correct horse"));

        expectEqual("regNo upper-cased", "RA2311-CS", Validation.normalizeRegNo(" ra2311-cs "));
        expectEqual("regNo null normalized", "", Validation.normalizeRegNo(null));
        expectEqual("regNo locale-independent", "TITLE", Validation.normalizeRegNo("title"));
        expectEqual("name inner spaces collapsed", "Aniket Mahto", Validation.normalizeFullName("  Aniket \t  Mahto "));
        expectEqual("name null normalized", "", Validation.normalizeFullName(null));
        expectValid("normalized name valid", Validation.validateFullName(Validation.normalizeFullName("Mary   Ann")));


        expectValid("name with Hindi vowel signs", Validation.validateFullName("\u0905\u0928\u093f\u0915\u0947\u0924 \u092e\u093e\u0939\u0924\u094b"));
        expectValid("decomposed accent", Validation.validateFullName(Validation.normalizeFullName("Jose\u0301")));
        expectEqual("name composed to NFC", "Jos\u00e9", Validation.normalizeFullName("Jose\u0301"));
        expectEqual("typographic apostrophe normalized", "D'Souza", Validation.normalizeFullName("D\u2019Souza"));
        expectInvalid("name starting with combining mark", Validation.validateFullName("\u0301AB"));
        expectInvalid("combining mark after space", Validation.validateFullName("Ann \u0301Lee"));

        expectEqual("name non-breaking spaces normalized", "Aniket Mahto", Validation.normalizeFullName("\u00a0Aniket\u00a0\u2003Mahto\u3000"));
        expectEqual("regNo pasted Unicode spaces removed", "RA2311", Validation.normalizeRegNo("\u00a0 ra2311\u3000"));
        expectEqual("regNo keeps inner characters", "RA 2311", Validation.normalizeRegNo("ra 2311"));

        expectInvalid("year with plus sign", Validation.validateYear("+2"));
        expectInvalid("year non-ASCII digit", Validation.validateYear("\u0662"));
        expectInvalid("semester non-ASCII digit", Validation.validateSemester("\uff13"));
        expectEqual("negative year is out of range", "Year must be between 1 and 5.", Validation.validateYear("-1"));
        expectEqual("huge semester is out of range", "Semester must be between 1 and 10.", Validation.validateSemester("99999999999"));
        expectValid("year with leading zero", Validation.validateYear("02"));

        for (int y = Validation.MIN_YEAR; y <= Validation.MAX_YEAR; y++) {
                    expectValid("first semester of year " + y, Validation.validateYearSemester("" + y, "" + (2 * y - 1)));
                    expectValid("second semester of year " + y, Validation.validateYearSemester("" + y, "" + (2 * y)));
                }
        expectInvalid("first year with eighth semester", Validation.validateYearSemester("1", "8"));
        expectInvalid("fifth year with first semester", Validation.validateYearSemester("5", "1"));
        expectEqual("year/semester check reports individual error", "Year is required.", Validation.validateYearSemester("", "2"));

        expectEqual("duplicate MySQL key recognized", "true", String.valueOf(Validation.isDuplicateKey(new java.sql.SQLException("dup", "23000", 1062))));
        expectEqual("other integrity error is not a duplicate", "false", String.valueOf(Validation.isDuplicateKey(new java.sql.SQLIntegrityConstraintViolationException("null value", "23000", 1048))));
        expectEqual("null exception is not a duplicate", "false", String.valueOf(Validation.isDuplicateKey(null)));
        System.out.println("ValidationTest: " + passed + " passed, " + failures + " failed");
        if (failures > 0) {
            System.exit(1);
        }
    }
}
