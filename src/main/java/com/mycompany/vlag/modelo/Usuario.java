/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.modelo;

/**
 *
 * @author Yorko
 */
public class Usuario {
    private int idEmpleado;
    private String nombre;
    private String cedulaEmpleado;
    private String telefono;
    private String direccion;
    private String usuario;
    private String rol;    // ej. "admin", "mesero", "cajero"
    private String estado; // ej. "activo", "inactivo"

    // Constructor vacío
    public Usuario() {
    }

    
    public Usuario(int idEmpleado, String nombre, String cedulaEmpleado, String telefono,
            String direccion, String usuario, String rol, String estado) {
        this.idEmpleado = idEmpleado;
        this.nombre = nombre;
        this.cedulaEmpleado = cedulaEmpleado;
        this.telefono = telefono;
        this.direccion = direccion;
        this.usuario = usuario;
        this.rol = rol;
        this.estado = estado;
    }

    // Getters y Setters
    public int getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(int idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCedulaEmpleado() {
        return cedulaEmpleado;
    }

    public void setCedulaEmpleado(String cedulaEmpleado) {
        this.cedulaEmpleado = cedulaEmpleado;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "Usuario{" +
                "idEmpleado=" + idEmpleado +
                ", nombre='" + nombre + '\'' +
                ", telefono='" + telefono + '\'' +
                ", direccion='" + direccion + '\'' +
                ", usuario='" + usuario + '\'' +
                ", rol='" + rol + '\'' +
                ", estado='" + estado + '\'' +
                '}';
    }
}
