package com.maninder.employeemanagement.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBUtils {
    private static final String URL =
            ConfigUtil.getProperty("db.url");

    private static final String USER =
            ConfigUtil.getProperty("db.username");

    private static final String PASSWORD =
            ConfigUtil.getProperty("db.password");

    private DBUtils() {} // Prevent object creation

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
