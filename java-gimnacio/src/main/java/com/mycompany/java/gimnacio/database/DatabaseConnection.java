/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.java.gimnacio.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Centraliza la configuración JDBC para que el resto del programa reutilice la conexión.
public class DatabaseConnection {

    // URL de conexión local: servidor XAMPP, puerto 3306 y base activafit_db.
    private static final String URL =
            "jdbc:mysql://localhost:3306/activafit_db?useSSL=false&serverTimezone=UTC";

    private static final String USER = "root";
    private static final String PASSWORD = "";

    // Devuelve una conexión abierta. El DAO debe cerrarla con try-with-resources.
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
