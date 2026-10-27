package com.mycompany.vlag.modelo;

public class Cliente {
    private int idCliente;
    private String nombre;
    private String apellido;
    private String cedula;
    private String direccion;
    private String telefono;

    public Cliente() {}

    // Constructor con parametros
    public Cliente(int idCliente, String nombre, String apellido, String cedula, String direccion, String telefono) {
        this.idCliente = idCliente;
        this.nombre = nombre;
        this.apellido = apellido;
        this.cedula = cedula;
        this.direccion = direccion;
        this.telefono = telefono;
    }

    public int getIdCliente() { 
        return idCliente; 
    }
    public void setIdCliente(int idCliente) { 
        this.idCliente = idCliente; 
    }

    public String getNombre() { 
        return nombre; 
    }
    public void setNombre(String nombre) { 
        this.nombre = nombre; 
    }

    public String getApellido() { 
        return apellido; 
    }
    public void setApellido(String apellido) { 
        this.apellido = apellido; 
    }

    public String getCedula() { 
        return cedula; 
    }
    public void setCedula(String cedula) { 
        this.cedula = cedula; 
    }

    public String getDireccion() { 
        return direccion; 
    }
    public void setDireccion(String direccion) { 
        this.direccion = direccion; 
    }

    public String getTelefono() { 
        return telefono; 
    }
    public void setTelefono(String telefono) { 
        this.telefono = telefono; 
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Cliente other = (Cliente) obj;
        return this.idCliente == other.idCliente;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(idCliente);
    }

    @Override
    public String toString() {
        if (cedula != null && !cedula.trim().isEmpty() && !"0".equals(cedula.trim())) {
            return nombre + " " + (apellido != null ? apellido : "") + " (C.I. " + cedula + ")";
        }
        return nombre + (apellido != null && !apellido.trim().isEmpty() ? " " + apellido : "");
    }
}
