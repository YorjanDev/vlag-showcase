/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.servicio;

/**
 * Excepción de reglas de negocio. Su mensaje está pensado para mostrarse
 * directamente al usuario en la interfaz.
 *
 * @author Neyris Añez, José González, Robinson Leon, Yorjan Varela
 */
public class ReglaNegocioException extends Exception {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
