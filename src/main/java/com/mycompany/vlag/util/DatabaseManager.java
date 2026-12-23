/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.util;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
/**
 *
 * @author LAB02 - PC06
 */
public class DatabaseManager {
    private static final String RUTA_CONFIG = "config.properties";

    // Constructor privado para evitar instanciación
    private DatabaseManager() {
    }

    private static Properties cargarConfiguracion() throws SQLException {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(RUTA_CONFIG)) {
            props.load(fis);
        } catch (IOException e) {
            throw new SQLException("No se pudo leer el archivo de configuración '" + RUTA_CONFIG + "'. "
                    + "Copia 'config.properties.example' a 'config.properties' y configura tus credenciales.", e);
        }

        String url = props.getProperty("db.url", "").trim();
        String usuario = props.getProperty("db.user", "").trim();
        if (url.isEmpty() || usuario.isEmpty()) {
            throw new SQLException("El archivo '" + RUTA_CONFIG + "' debe definir 'db.url' y 'db.user'.");
        }
        return props;
    }

    /**
     * Establece y devuelve una nueva conexión a la base de datos.
     * @return Connection objeto
     * @throws SQLException si ocurre un error al conectar
     */
    public static Connection obtenerConexion() throws SQLException {
        Properties props = cargarConfiguracion();
        String url = props.getProperty("db.url").trim();
        String usuario = props.getProperty("db.user").trim();
        String contrasena = props.getProperty("db.password", "");

        try {
            return DriverManager.getConnection(url, usuario, contrasena);
        } catch (SQLException e) {
            System.err.println("Error al conectar a la base de datos: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
}
