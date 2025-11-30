package com.bibliotecadonbosco.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase para gestionar la conexión a la base de datos MariaDB/MySQL
 * Implementa el patrón Singleton para una única instancia de conexión
 */
public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;
    
    // Configuración de la base de datos - ajusta estos valores según tu entorno
    private final String URL = "jdbc:mysql://localhost:3306/bibliotecadonbosco";
    private final String USER = "root";
    private final String PASSWORD = "";
    private final String DRIVER = "com.mysql.cj.jdbc.Driver";
    
    private DatabaseConnection() {
        try {
            Class.forName(DRIVER);
            this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✅ Conexión a la base de datos establecida");
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("❌ Error al conectar con la base de datos: " + e.getMessage());
            throw new RuntimeException("Error en la conexión a la base de datos", e);
        }
    }
    
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }
    
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                reconnect();
            }
        } catch (SQLException e) {
            System.err.println("❌ Error verificando conexión: " + e.getMessage());
            reconnect();
        }
        return connection;
    }
    
    private void reconnect() {
        try {
            this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✅ Conexión reestablecida");
        } catch (SQLException e) {
            System.err.println("❌ Error al reconectar: " + e.getMessage());
            throw new RuntimeException("Error al reconectar con la base de datos", e);
        }
    }
    
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✅ Conexión cerrada");
            }
        } catch (SQLException e) {
            System.err.println("❌ Error cerrando conexión: " + e.getMessage());
        }
    }
    
    /**
     * Verifica si la conexión está activa
     */
    public boolean isConnectionValid() {
        try {
            return connection != null && !connection.isClosed() && connection.isValid(5);
        } catch (SQLException e) {
            return false;
        }
    }
}