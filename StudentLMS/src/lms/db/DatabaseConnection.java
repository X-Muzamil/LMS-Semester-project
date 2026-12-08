package lms.db;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DatabaseConnection {

    private static String url = "jdbc:mysql://localhost:3306/studentlms";
    private static String user = "root";
    private static String password = "M1H2S3@S";

    private static void loadSettings() {
        if (url != null) {
            return;
        }
        try {
            InputStream stream = DatabaseConnection.class.getClassLoader().getResourceAsStream("database.properties");
            if (stream == null) {
                throw new RuntimeException("database.properties file was not found.");
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(stream, "UTF-8"));
            String line = reader.readLine();
            while (line != null) {
                line = line.trim();
                int equalsAt = line.indexOf('=');
                if (line.length() > 0 && line.charAt(0) != '#' && equalsAt > 0) {
                    String key = line.substring(0, equalsAt).trim();
                    String value = line.substring(equalsAt + 1).trim();
                    if (key.equals("db.url")) {
                        url = value;
                    } else if (key.equals("db.user")) {
                        user = value;
                    } else if (key.equals("db.password")) {
                        password = value;
                    }
                }
                line = reader.readLine();
            }
            reader.close();
        } catch (java.io.IOException e) {
            throw new RuntimeException("Could not read database.properties: " + e.getMessage());
        }
        if (url == null || user == null || password == null) {
            url = null;
            throw new RuntimeException("database.properties must contain db.url, db.user and db.password.");
        }
    }

    public static Connection getConnection() throws SQLException {
        loadSettings();
        return DriverManager.getConnection(url, user, password);
    }

    public static PreparedStatement prepareScrollable(Connection connection, String sql) throws SQLException {
        return connection.prepareStatement(sql, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
    }

    public static int countRows(ResultSet resultSet) throws SQLException {
        resultSet.last();
        int rows = resultSet.getRow();
        resultSet.beforeFirst();
        return rows;
    }

    public static String describe(SQLException e) {
        if (e.getErrorCode() == 1062) {
            return "This value already exists in the database.";
        }
        if (e.getErrorCode() == 1451) {
            return "This record is still used by other records.";
        }
        return "Database error: " + e.getMessage();
    }
}
