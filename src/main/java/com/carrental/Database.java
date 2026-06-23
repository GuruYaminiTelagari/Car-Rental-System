package com.carrental;

import java.sql.*;

public final class Database {
    // Change these three values to match your local MySQL installation.
    private static final String URL = "jdbc:mysql://localhost:3306/car_rental_db?useSSL=false&serverTimezone=Asia/Kolkata";
    private static final String USER = "root";
    private static final String PASSWORD = "root";
    private Database() { }
    public static Connection connect() throws SQLException { return DriverManager.getConnection(URL, USER, PASSWORD); }
}
