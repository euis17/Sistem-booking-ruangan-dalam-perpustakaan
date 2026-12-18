/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author ASUS
 */
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class KoneksiPostgres {
    private static final String DEFAULT_URL = "jdbc:postgresql://localhost:5432/booking_perpus";
    private static final String DEFAULT_USER = "postgres";
    private static final String DEFAULT_PASS = "postgres";

    private final String url;
    private final String user;
    private final String password;

    public KoneksiPostgres() {
        this(
                resolveConfig("DB_URL", "db.url", DEFAULT_URL),
                resolveConfig("DB_USER", "db.user", DEFAULT_USER),
                resolveConfig("DB_PASS", "db.pass", DEFAULT_PASS)
        );
    }

    public KoneksiPostgres(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private static String resolveConfig(String envKey, String propKey, String fallback) {
        String propVal = System.getProperty(propKey);
        if (propVal != null && !propVal.isBlank()) {
            return propVal.trim();
        }
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isBlank()) {
            return envVal.trim();
        }
        return fallback;
    }
}
