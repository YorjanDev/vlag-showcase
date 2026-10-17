/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.modelo;

/**
 *
 * @author Neyris Añez, Jose González, Robinson León, Yorjan Varela
 */
public class Producto {
    private int idProducto;
    private int idCategoria;
    private String nombre;
    private String descripcion;
    private double precioUsd;
    private String estado;
    
    //constructor vacio
    public Producto (){}
    
    public Producto(int idProducto, int idCategoria, String nombre, String descripcion, double precioUsd, String estado) {
        this.idProducto = idProducto;
        this.idCategoria = idCategoria;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precioUsd = precioUsd;
        this.estado = estado;
    }
    
    public int getIdProducto() { 
        return idProducto; 
    }
    
    public void setIdProducto(int idProducto) { 
        this.idProducto = idProducto; 
    }

    public int getIdCategoria() { 
        return idCategoria; 
    }
    
    public void setIdCategoria(int idCategoria) { 
        this.idCategoria = idCategoria; 
    }

    public String getNombre() { 
        return nombre; 
    }
    
    public void setNombre(String nombre) { 
        this.nombre = nombre; 
    }

    public String getDescripcion() { 
        return descripcion; 
    }
    
    public void setDescripcion(String descripcion) { 
        this.descripcion = descripcion; 
    }

    public double getPrecioUsd() { 
        return precioUsd; 
    }
    public void setPrecioUsd(double precioUsd) { 
        this.precioUsd = precioUsd; 
    }

    public String getEstado() { 
        return estado; 
    }
    
    public void setEstado(String estado) { 
        this.estado = estado; 
    }
    
    public double getPrecioEnBolivares(double tasaBcv) {
        return this.precioUsd * tasaBcv; // Retorna el precio calculado en VES
    }
    
    
}
