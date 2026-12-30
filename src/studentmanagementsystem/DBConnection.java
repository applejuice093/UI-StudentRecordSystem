package studentmanagementsystem;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Creates JDBC connections to the MySQL database.
 *
 * Connection settings are read from environment variables so that no
 * credentials need to be stored in source control:
 *   SRS_DB_URL  (default: jdbc:mysql://localhost:3306/studentdb?connectTimeout=5000)
 *   SRS_DB_USER (default: root)
 *   SRS_DB_PASS (default: empty)
 */
public class DBConnection {

    // connectTimeout (ms) makes a stopped MySQL server fail fast with an error
    // dialog instead of freezing the Swing window for the OS TCP timeout.
    static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/studentdb?connectTimeout=5000";
    static final String DEFAULT_USER = "root";

    private DBConnection() {
    }

    static String setting(String name, String fallback) {
        String value = System.getenv(name);
        return (value == null || value.isBlank()) ? fallback : value;
    }

    /**
     * Passwords are significant as written. Unlike the URL and user name, a
     * password made entirely of spaces must not be replaced by an empty one.
     */
    static String passwordSetting(String value) {
        return value == null ? "" : value;
    }

    /**
     * Returns the trimmed URL, or throws when it is not a JDBC URL. A common
     * mistake is SRS_DB_URL=localhost:3306/studentdb; say what is expected
     * instead of surfacing the generic "No suitable driver" error.
     */
    static String checkUrl(String url) throws SQLException {
        String trimmed = url == null ? "" : url.trim();
        if (!trimmed.startsWith("jdbc:")) {
            throw new SQLException("SRS_DB_URL must be a JDBC URL such as " + DEFAULT_URL
                    + " (got '" + redactUrl(trimmed) + "').", "08001");
        }
        return trimmed;
    }

    /** Hides credentials that someone may have embedded in a database URL. */
    static String redactUrl(String url) {
        return url
                .replaceAll("(?i)((?:password|passwd|pwd)=)[^&;]*", "$1***")
                .replaceAll("(//[^/?#:@\\s]+:)[^/?#]*@", "$1***@");
    }

    public static Connection getConnection() throws SQLException {
        String url = checkUrl(setting("SRS_DB_URL", DEFAULT_URL));
        try {
            return DriverManager.getConnection(
                    url,
                    setting("SRS_DB_USER", DEFAULT_USER),
                    passwordSetting(System.getenv("SRS_DB_PASS")));
        } catch (SQLException ex) {
            // "No suitable driver" almost always means Connector/J is missing from
            // the classpath; say so instead of surfacing the cryptic JDBC message.
            if ("08001".equals(ex.getSQLState()) && ex.getMessage() != null
                    && ex.getMessage().startsWith("No suitable driver")) {
                throw new SQLException("MySQL JDBC driver not found for " + redactUrl(url)
                        + ". Add mysql-connector-j to the classpath (make run MYSQL_JAR=...).",
                        ex.getSQLState(), ex);
            }
            throw ex;
        }
    }
}
