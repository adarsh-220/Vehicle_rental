package dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * DBConnection — singleton that loads DB credentials from db.properties
 * and vends a single reusable JDBC Connection.
 *
 * Reading credentials from a properties file (never hard-coded) satisfies
 * the external-configuration requirement. The singleton pattern ensures
 * only one connection is opened for the lifetime of the application.
 */
public class DBConnection {

    private static Connection instance = null;

    /** Private constructor prevents direct instantiation. */
    private DBConnection() {}

    /**
     * Returns the singleton Connection, creating it on first call.
     * Loads url/user/password from db.properties on the classpath.
     *
     * @throws SQLException if the JDBC driver cannot connect
     * @throws IOException  if db.properties cannot be found or read
     */
    public static Connection getConnection() throws SQLException, IOException {
        if (instance == null || instance.isClosed()) {
            Properties props = loadProperties();
            String url      = props.getProperty("db.url");
            String user     = props.getProperty("db.user");
            String password = props.getProperty("db.password");
            instance = DriverManager.getConnection(url, user, password);
        }
        return instance;
    }

    /**
     * Loads db.properties from the classpath root.
     * Throws IOException with a clear message if the file is missing.
     */
    private static Properties loadProperties() throws IOException {
        Properties props = new Properties();
        try (InputStream in = DBConnection.class
                .getClassLoader()
                .getResourceAsStream("db.properties")) {

            if (in == null) {
                throw new IOException(
                    "db.properties not found on classpath. " +
                    "Copy db.properties to the project root and include it when compiling.");
            }
            props.load(in);
        }
        return props;
    }

    /**
     * Closes the singleton connection — call on application shutdown.
     */
    public static void closeConnection() {
        if (instance != null) {
            try {
                instance.close();
            } catch (SQLException ignored) {
                // Best-effort close on shutdown; nothing useful to do here.
            } finally {
                instance = null;
            }
        }
    }
}
