/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.servicio;

import com.mycompany.vlag.dao.UsuarioDAO;
import com.mycompany.vlag.modelo.Usuario;
import com.mycompany.vlag.util.PasswordUtil;
import java.sql.SQLException;
/**
/**
 *
 * @author Usuario
 */
public class AutenticacionService {
    private UsuarioDAO usuarioDAO;
    
    public AutenticacionService() {
        this.usuarioDAO = new UsuarioDAO(); // Instanciamos el DAO
    }
    public Usuario autenticar(String nombreUsuario, String clavePlana) throws SQLException {
        
        // Validación básica de campos vacíos
        if (nombreUsuario == null || nombreUsuario.trim().isEmpty() ||
            clavePlana == null || clavePlana.isEmpty()) {
            return null;
        }

        // 1. Obtiene la contraseña hasheada usando usuarioDAO.obtenerHashContrasena()
        String claveHash = usuarioDAO.obtenerHashContrasena(nombreUsuario);

        if (claveHash == null) {
            return null; // El usuario no existe o no está activo
        }

        // 2. Compara la clave ingresada con el hash guardado en BD
        if (PasswordUtil.verificarContrasena(clavePlana, claveHash)) {
            // 3. Devuelve los datos del usuario usando usuarioDAO.obtenerPorNombreUsuario()
            return usuarioDAO.obtenerPorNombreUsuario(nombreUsuario);
        }

        return null; // Contraseña incorrecta
    }
    
}
