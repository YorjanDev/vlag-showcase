/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.dao;

import com.mycompany.vlag.modelo.Usuario;
import com.mycompany.vlag.util.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


import java.util.ArrayList; 
import java.util.List; 

/**
 *
 * @author Neyris Añez, José González, Robinson Leon, Yorjan Varela
 */
public class UsuarioDAO {
    /**
     * Busca un usuario por su nombre de usuario en la base de datos.
     * Devuelve el usuario con su ID, nombre de usuario, hash de contraseña y rol.
     * @param nombreUsuario El nombre de usuario a buscar.
     * @return Un objeto Usuario si se encuentra, o null si no.
     * @throws SQLException Si ocurre un error durante la consulta.
     */
public Usuario obtenerPorNombreUsuario(String nombreUsuario) throws SQLException {
        String sql = "SELECT id_empleado, nombre, cedula_empleado, telefono, usuario, rol, estado " +
                     "FROM empleado WHERE usuario = ? AND estado = 'activo'";
        
        Usuario usuario = null;

        try (Connection conexion = DatabaseManager.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, nombreUsuario);

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    usuario = new Usuario();
                    usuario.setIdEmpleado(resultado.getInt("id_empleado"));
                    usuario.setNombre(resultado.getString("nombre"));
                    usuario.setCedulaEmpleado(resultado.getString("cedula_empleado"));
                    usuario.setTelefono(resultado.getString("telefono"));
                    usuario.setUsuario(resultado.getString("usuario"));
                    usuario.setRol(resultado.getString("rol"));
                    usuario.setEstado(resultado.getString("estado"));
                }
            }
        }
        return usuario;
    }

    public String obtenerHashContrasena(String nombreUsuario) throws SQLException {
        String sql = "SELECT contrasena FROM empleado WHERE usuario = ? AND estado = 'activo'";

        try (Connection conexion = DatabaseManager.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, nombreUsuario);

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getString("contrasena");
                }
            }
        }
        return null;
    }

    public boolean crearUsuario(Usuario usuario, String claveHash) throws SQLException {
        String sql = "INSERT INTO empleado (nombre, cedula_empleado, telefono, usuario, contrasena, rol, estado) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = DatabaseManager.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, usuario.getNombre());
            sentencia.setString(2, usuario.getCedulaEmpleado());
            sentencia.setString(3, usuario.getTelefono());
            sentencia.setString(4, usuario.getUsuario());
            sentencia.setString(5, claveHash);
            sentencia.setString(6, usuario.getRol());
            sentencia.setString(7, usuario.getEstado() != null ? usuario.getEstado() : "Activo");

            return sentencia.executeUpdate() > 0;
        }
    }

    public boolean actualizarUsuario(Usuario usuario) throws SQLException {
        String sql = "UPDATE empleado SET nombre = ?, cedula_empleado = ?, telefono = ?, usuario = ?, rol = ?, estado = ? " +
                     "WHERE id_empleado = ?";

        try (Connection conexion = DatabaseManager.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, usuario.getNombre());
            sentencia.setString(2, usuario.getCedulaEmpleado());
            sentencia.setString(3, usuario.getTelefono());
            sentencia.setString(4, usuario.getUsuario());
            sentencia.setString(5, usuario.getRol());
            sentencia.setString(6, usuario.getEstado());
            sentencia.setInt(7, usuario.getIdEmpleado());

            return sentencia.executeUpdate() > 0;
        }
    }

    public boolean actualizarContrasena(int idEmpleado, String nuevaClave) throws SQLException {
        String sql = "UPDATE empleado SET contrasena = ? WHERE id_empleado = ?";

        try (Connection conexion = DatabaseManager.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, nuevaClave);
            sentencia.setInt(2, idEmpleado);

            return sentencia.executeUpdate() > 0;
        }
    }

    public boolean desactivarUsuario(int idEmpleado) throws SQLException {
        String sql = "UPDATE empleado SET estado = 'Inactivo' WHERE id_empleado = ?";

        try (Connection conexion = DatabaseManager.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idEmpleado);
            return sentencia.executeUpdate() > 0;
        }
    }

    public Usuario obtenerPorId(int idEmpleado) throws SQLException {
        String sql = "SELECT id_empleado, nombre, cedula_empleado, telefono, usuario, rol, estado " +
                     "FROM empleado WHERE id_empleado = ?";

        try (Connection conexion = DatabaseManager.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idEmpleado);

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    Usuario usuario = new Usuario();
                    usuario.setIdEmpleado(resultado.getInt("id_empleado"));
                    usuario.setNombre(resultado.getString("nombre"));
                    usuario.setCedulaEmpleado(resultado.getString("cedula_empleado"));
                    usuario.setTelefono(resultado.getString("telefono"));
                    usuario.setUsuario(resultado.getString("usuario"));
                    usuario.setRol(resultado.getString("rol"));
                    usuario.setEstado(resultado.getString("estado"));
                    return usuario;
                }
            }
        }
        return null;
    }

    public List<Usuario> obtenerTodosLosUsuarios() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT id_empleado, nombre, cedula_empleado, telefono, usuario, rol, estado " +
                     "FROM empleado ORDER BY nombre ASC";

        try (Connection conexion = DatabaseManager.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                Usuario usuario = new Usuario();
                usuario.setIdEmpleado(resultado.getInt("id_empleado"));
                usuario.setNombre(resultado.getString("nombre"));
                usuario.setCedulaEmpleado(resultado.getString("cedula_empleado"));
                usuario.setTelefono(resultado.getString("telefono"));
                usuario.setUsuario(resultado.getString("usuario"));
                usuario.setRol(resultado.getString("rol"));
                usuario.setEstado(resultado.getString("estado"));

                lista.add(usuario);
            }
        }
        return lista;
    }

    public boolean existeNombreUsuario(String nombreUsuario, int idExcluir) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM empleado WHERE usuario = ?");
        
        if (idExcluir > 0) {
            sql.append(" AND id_empleado != ?");
        }

        try (Connection conexion = DatabaseManager.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql.toString())) {

            sentencia.setString(1, nombreUsuario);
            
            if (idExcluir > 0) {
                sentencia.setInt(2, idExcluir);
            }

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean existeCedula(String cedula, int idExcluir) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM empleado WHERE cedula_empleado = ?");

        if (idExcluir > 0) {
            sql.append(" AND id_empleado != ?");
        }

        try (Connection conexion = DatabaseManager.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql.toString())) {

            sentencia.setString(1, cedula);

            if (idExcluir > 0) {
                sentencia.setInt(2, idExcluir);
            }

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt(1) > 0;
                }
            }
        }
        return false;
    }
}
