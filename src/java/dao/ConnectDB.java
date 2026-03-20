/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.InputStream;
import java.util.Properties;

/**
 *
 * @author Gigabyte
 */
public class ConnectDB {

    public static Connection getConnection() throws ClassNotFoundException, SQLException {
        Properties p = new Properties();
        try (InputStream is = ConnectDB.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (is != null) {
                p.load(is);
            }
        } catch (Exception e) {
            // fallback to defaults below
        }

        String host = p.getProperty("db.host", "localhost");
        String port = p.getProperty("db.port", "1433");
        String name = p.getProperty("db.name", "ProductIntro");
        String user = p.getProperty("db.user", "sa");
        String pass = p.getProperty("db.pass", "05022005kha456");
        String params = p.getProperty("db.params", "encrypt=true;trustServerCertificate=true");

        Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        String url = "jdbc:sqlserver://" + host + ":" + port + ";databaseName=" + name;
        if (params != null && !params.trim().isEmpty()) {
            url += ";" + params;
        }
        return DriverManager.getConnection(url, user, pass);
    }
}
