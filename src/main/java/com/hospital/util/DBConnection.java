package com.hospital.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton Pattern.
 *
 * There is only ONE DBConnection object in the whole program (the "manager" /
 * "helper"). Every DAO asks this single object for a Connection instead of
 * creating its own copy of the URL/USER/PASSWORD or building a new helper
 * object every time.
 *
 * IMPORTANT: Singleton here means ONE MANAGER OBJECT, not one permanent
 * open database Connection. Every call to getConnection() still opens a
 * brand-new JDBC Connection, and the DAO that asked for it is responsible
 * for closing it (we do that with try-with-resources in the DAO classes).
 * Keeping a single Connection open for the whole program would cause
 * problems (timeouts, one thread blocking another), so we never do that.
 *
 * How the Singleton is built:
 *   1. private static instance   -> the one and only object, hidden from outside
 *   2. private constructor       -> nobody outside this class can write "new DBConnection()"
 *   3. public static getInstance() -> the only door in; always hands back the same object
 */
public class DBConnection {

    // Same on every teammate's laptop (created by database/schema.sql)
    private static final String URL      = "jdbc:mysql://localhost:3306/hospital_db";
    private static final String USER     = "hms_user";
    private static final String PASSWORD = "hms123";

    // 1. The single instance. Starts as null; created only once, the first
    //    time someone calls getInstance().
    private static DBConnection instance;

    // 2. Private constructor: blocks "new DBConnection()" from anywhere else
    //    in the project. The only way to get this object is getInstance().
    private DBConnection() {
    }

    // 3. The one door in. Lazily creates the instance the first time, then
    //    always returns that same object on every later call.
    public static DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    /**
     * Opens and returns a brand-new JDBC Connection.
     * Usage in a DAO:
     *     try (Connection con = DBConnection.getInstance().getConnection()) { ... }
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Quick check used at program start
    public boolean testConnection() {
        try (Connection con = getConnection()) {
            return con != null;
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            return false;
        }
    }
}
