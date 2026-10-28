/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.modelo;

import java.math.BigDecimal;

/**
 * Producto del catálogo (menú) del restaurante. El precio se maneja siempre
 * con {@link BigDecimal} según las reglas de dinero del proyecto.
 *
 * @author Yorko
 */
public class Producto {

    public static final String ESTADO_ACTIVO = "Activo";
    public static final String ESTADO_INACTIVO = "Inactivo";

    private int idProducto;
    private int idCategoria;
    private String nombreCategoria; // campo de apoyo para mostrar el JOIN
    private String nombre;
    private String descripcion;
    private BigDecimal precioUsd;
    private String estado;
    private String imagen;

    // Constructor vacío
    public Producto() {
    }

    public Producto(int idProducto, int idCategoria, String nombre, String descripcion,
            BigDecimal precioUsd, String estado, String imagen) {
        this.idProducto = idProducto;
        this.idCategoria = idCategoria;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precioUsd = precioUsd;
        this.estado = estado;
        this.imagen = imagen;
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

    public String getNombreCategoria() {
        return nombreCategoria;
    }

    public void setNombreCategoria(String nombreCategoria) {
        this.nombreCategoria = nombreCategoria;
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

    public BigDecimal getPrecioUsd() {
        return precioUsd;
    }

    public void setPrecioUsd(BigDecimal precioUsd) {
        this.precioUsd = precioUsd;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
    
    
    public String getImagen(){
      return imagen;
    }

    

    public void setImagen(String imagen){
       this.imagen = imagen;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
