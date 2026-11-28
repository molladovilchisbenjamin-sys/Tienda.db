package com.datapars.libreria.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
    
public class DatabaseConnection {
    private static final String URL = "jdbc:sqlite:libreria.db";
    private static Connection connection = null;

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL);
        }
        return connection;
    }
}