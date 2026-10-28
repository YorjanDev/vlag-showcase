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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List; 


public class Pedido {
      private int idPedido;
    private int idEmpleado;
    private Integer idMesa; 
    private int idCliente;
    private LocalDateTime fechaHora;
    private String tipoPedido;
    private String estado;     
 
    private String nombreCliente;
    private String nombreEmpleado;
    private Integer numeroMesa;
   
    private List<DetallePedido> detalles;
   
    public Pedido() {
        this.detalles = new ArrayList<>();
        this.estado = "Pendiente";
        this.tipoPedido = "Mesa";
    }
  
    public Pedido(int idEmpleado, Integer idMesa, int idCliente, String tipoPedido, List<DetallePedido> detalles) {
        this();
        this.idEmpleado = idEmpleado;
        this.idMesa = idMesa;
        this.idCliente = idCliente;
        this.tipoPedido = tipoPedido;
        this.fechaHora = LocalDateTime.now();
        if (detalles != null) {
            this.detalles = detalles;
        }
    }
   
    public Pedido(int idPedido, int idEmpleado, Integer idMesa, int idCliente, LocalDateTime fechaHora, String tipoPedido, String estado) {
        this();
        this.idPedido = idPedido;
        this.idEmpleado = idEmpleado;
        this.idMesa = idMesa;
        this.idCliente = idCliente;
        this.fechaHora = fechaHora;
        this.tipoPedido = tipoPedido;
        this.estado = estado;
    }
 
    public BigDecimal getTotalUsd() {
        BigDecimal total = BigDecimal.ZERO;
        if (detalles != null) {
            for (DetallePedido dp : detalles) {
                total = total.add(dp.getSubtotalUsd());
            }
        }
        return total;
    }
    
    public int getIdPedido() {
        return idPedido;
    }
    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }
    public int getIdEmpleado() {
        return idEmpleado;
    }
    public void setIdEmpleado(int idEmpleado) {
        this.idEmpleado = idEmpleado;
    }
    public Integer getIdMesa() {
        return idMesa;
    }
    public void setIdMesa(Integer idMesa) {
        this.idMesa = idMesa;
    }
    public int getIdCliente() {
        return idCliente;
    }
    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }
    public LocalDateTime getFechaHora() {
        return fechaHora;
    }
    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }
    public String getTipoPedido() {
        return tipoPedido;
    }
    public void setTipoPedido(String tipoPedido) {
        this.tipoPedido = tipoPedido;
    }
    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) {
        this.estado = estado;
    }
    public String getNombreCliente() {
        return nombreCliente;
    }
    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }
    public String getNombreEmpleado() {
        return nombreEmpleado;
    }
    public void setNombreEmpleado(String nombreEmpleado) {
        this.nombreEmpleado = nombreEmpleado;
    }
    public Integer getNumeroMesa() {
        return numeroMesa;
    }
    public void setNumeroMesa(Integer numeroMesa) {
        this.numeroMesa = numeroMesa;
    }
    public List<DetallePedido> getDetalles() {
        return detalles;
    }
    public void setDetalles(List<DetallePedido> detalles) {
        this.detalles = detalles;
    }
    public void agregarDetalle(DetallePedido detalle) {
        if (this.detalles == null) {
            this.detalles = new ArrayList<>();
        }
        this.detalles.add(detalle);
    }
    
}
