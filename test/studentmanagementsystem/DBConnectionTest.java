package studentmanagementsystem;

import java.sql.SQLException;

/**
 * Tests for {@link DBConnection} that need no database: they run without
 * the MySQL driver on the classpath. Run with `make test`.
 */
public class DBConnectionTest {

    private static int failures = 0;
    private static int passed = 0;

    private static void check(String what, boolean condition) {
        if (condition) { passed++; } else { failures++; System.err.println("FAIL: " + what); }
    }

    public static void main(String[] args) {
        check("unset variable falls back", DBConnection.setting("SRS_TEST_SURELY_UNSET_VAR", "fb").equals("fb"));

        boolean threw = false;
        try {
            DBConnection.getConnection().close();
        } catch (SQLException ex) {
            threw = true;
            String msg = String.valueOf(ex.getMessage());
            // Only meaningful when no driver is present (the case under `make test`).
            check("missing driver gives a helpful message", msg.contains("mysql-connector-j"));
        }
        check("connection fails without a driver", threw);

        check("default URL is a JDBC URL", DBConnection.DEFAULT_URL.startsWith("jdbc:mysql://"));
        try {
            check("JDBC URL is trimmed", DBConnection.checkUrl("  jdbc:mysql://db:3306/x ").equals("jdbc:mysql://db:3306/x"));
        } catch (SQLException ex) {
            check("valid JDBC URL accepted: " + ex.getMessage(), false);
        }
        boolean rejected = false;
        try {
            DBConnection.checkUrl("localhost:3306/studentdb");
        } catch (SQLException ex) {
            rejected = ex.getMessage().contains("must be a JDBC URL");
        }
        check("non-JDBC URL rejected with a clear message", rejected);


        check("unset database password is empty", DBConnection.passwordSetting(null).isEmpty());
        check("database password keeps surrounding spaces", DBConnection.passwordSetting(" secret ").equals(" secret "));
        check("whitespace-only database password preserved", DBConnection.passwordSetting("   ").equals("   "));

        check("query password redacted", DBConnection.redactUrl("jdbc:mysql://db/x?user=a&Password=secret&ssl=true")
                        .equals("jdbc:mysql://db/x?user=a&Password=***&ssl=true"));
        check("user-info password redacted", DBConnection.redactUrl("mysql://a:secret@db/x").equals("mysql://a:***@db/x"));
        check("URL without credentials unchanged", DBConnection.redactUrl(DBConnection.DEFAULT_URL).equals(DBConnection.DEFAULT_URL));
        try {
                    DBConnection.checkUrl("mysql://a:secret@db/x");
                    check("invalid URL with credentials rejected", false);
                } catch (SQLException ex) {
                    check("invalid URL error hides password", !ex.getMessage().contains("secret"));
                }
        System.out.println("DBConnectionTest: " + passed + " passed, " + failures + " failed");
        if (failures > 0) {
            System.exit(1);
        }
    }
}
