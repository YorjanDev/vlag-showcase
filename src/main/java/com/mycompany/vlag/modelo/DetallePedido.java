/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.modelo;

/**
 *
 * @author cj
 */
import java.math.BigDecimal;

public class DetallePedido {
    private int idDetalle;
    private int idPedido;
    private int idProducto;
    private int cantidad;
    private BigDecimal precioUnitarioUsd;
    private String notas;
   
    private String nombreProducto;
   
    public DetallePedido() {
    }

    public DetallePedido(int idProducto, String nombreProducto, int cantidad, BigDecimal precioUnitarioUsd, String notas) {
        this.idProducto = idProducto;
        this.nombreProducto = nombreProducto;
        this.cantidad = cantidad;
        this.precioUnitarioUsd = precioUnitarioUsd;
        this.notas = notas;
    }
    
    public DetallePedido(int idDetalle, int idPedido, int idProducto, String nombreProducto, int cantidad, BigDecimal precioUnitarioUsd, String notas) {
        this.idDetalle = idDetalle;
        this.idPedido = idPedido;
        this.idProducto = idProducto;
        this.nombreProducto = nombreProducto;
        this.cantidad = cantidad;
        this.precioUnitarioUsd = precioUnitarioUsd;
        this.notas = notas;
    }
    
    public BigDecimal getSubtotalUsd() {
        if (precioUnitarioUsd == null) {
            return BigDecimal.ZERO;
        }
        return precioUnitarioUsd.multiply(BigDecimal.valueOf(cantidad));
    }
  
    public int getIdDetalle() {
        return idDetalle;
    }
    public void setIdDetalle(int idDetalle) {
        this.idDetalle = idDetalle;
    }
    public int getIdPedido() {
        return idPedido;
    }
    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }
    public int getIdProducto() {
        return idProducto;
    }
    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }
    public int getCantidad() {
        return cantidad;
    }
    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
    public BigDecimal getPrecioUnitarioUsd() {
        return precioUnitarioUsd;
    }
    public void setPrecioUnitarioUsd(BigDecimal precioUnitarioUsd) {
        this.precioUnitarioUsd = precioUnitarioUsd;
    }
    public String getNotas() {
        return notas;
    }
    public void setNotas(String notas) {
        this.notas = notas;
    }
    public String getNombreProducto() {
        return nombreProducto;
    }
    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }
    
}
