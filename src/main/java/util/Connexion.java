package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Connexion {

    private static String URL = "jdbc:mysql://localhost:3306/freelance_db";
    private static String USER = "root";
    private static String PASSWORD = "";

    public static void setConfig(String url, String user, String password) {
        URL = url;
        USER = user;
        PASSWORD = password;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
