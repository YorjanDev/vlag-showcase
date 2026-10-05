/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.util;
import org.mindrot.jbcrypt.BCrypt;
/**
 *
 * @author Neyris Añez, José González, Robinson León, Yorjan Varela
 */
public class PasswordUtil {
    
     private PasswordUtil() {
    } // Constructor privado
     
     public static String hashContrasena(String contrasenaPlana) {
        return BCrypt.hashpw(contrasenaPlana, BCrypt.gensalt(12));
    }
     
    public static boolean verificarContrasena(String contrasenaPlana, String contrasenaHasheada) {
        try {
            return BCrypt.checkpw(contrasenaPlana, contrasenaHasheada);
        } catch (IllegalArgumentException e) {
            // Esto puede ocurrir si el hash no es válido o es null.
            // En un sistema real, se registraría este evento.
            System.err.println("Error al verificar contraseña: formato de hash inválido. " + e.getMessage());
            return false;
        }
    }

      public static void main(String[] args) {
        String contrasenaAdmin = "123456";
        String hashAdmin = hashContrasena(contrasenaAdmin);
        System.out.println("Hash para 'admin123': " + hashAdmin);
        // Copia este hash para insertarlo en tu BD para el usuario 'admin'

        String contrasenaUsuario = "usuario123";
        String hashUsuario = hashContrasena(contrasenaUsuario);
        System.out.println("Hash para 'usuario123': " + hashUsuario);
        // Copia este hash para insertarlo en tu BD para el usuario 'usuario'
    }
     
     
     
}
