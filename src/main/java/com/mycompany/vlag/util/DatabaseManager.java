/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.util;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
/**
 *
 * @author LAB02 - PC06
 */
public class DatabaseManager {
    // Configuración de la conexión a tu base de datos
    private static final String URL = "jdbc:mysql://localhost:3306/restaurantecomandas";
    private static final String USUARIO_DB = "root";
    private static final String CONTRASENA_DB = "";

    // Constructor privado para evitar instanciación
    private DatabaseManager() {
    }

    /**
     * Establece y devuelve una nueva conexión a la base de datos.
     * @return Connection objeto
     * @throws SQLException si ocurre un error al conectar
     */
    public static Connection obtenerConexion() throws SQLException {
        try {
            return DriverManager.getConnection(URL, USUARIO_DB, CONTRASENA_DB);
        } catch (SQLException e) {
            System.err.println("Error al conectar a la base de datos: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
}
