package com.mycompany.vlag.modelo;

import java.time.LocalDateTime;

/**
 * Modelo de comanda pendiente
 */
public class ComandaPendiente {

    private int idPedido;
    private Integer idMesa;
    private Integer numeroMesa;
    private int idCliente;
    private String nombreCliente;
    private String cedulaCliente;
    private String tipoPedido;
    private String estado;
    private LocalDateTime fechaHora;

    public ComandaPendiente() {
    }

    public ComandaPendiente(int idPedido, Integer idMesa, Integer numeroMesa, int idCliente, 
                            String nombreCliente, String cedulaCliente, String tipoPedido, 
                            String estado, LocalDateTime fechaHora) {
        this.idPedido = idPedido;
        this.idMesa = idMesa;
        this.numeroMesa = numeroMesa;
        this.idCliente = idCliente;
        this.nombreCliente = nombreCliente;
        this.cedulaCliente = cedulaCliente;
        this.tipoPedido = tipoPedido;
        this.estado = estado;
        this.fechaHora = fechaHora;
    }

    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public Integer getIdMesa() {
        return idMesa;
    }

    public void setIdMesa(Integer idMesa) {
        this.idMesa = idMesa;
    }

    public Integer getNumeroMesa() {
        return numeroMesa;
    }

    public void setNumeroMesa(Integer numeroMesa) {
        this.numeroMesa = numeroMesa;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getCedulaCliente() {
        return cedulaCliente;
    }

    public void setCedulaCliente(String cedulaCliente) {
        this.cedulaCliente = cedulaCliente;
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

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    @Override
    public String toString() {
        String mesaStr = (numeroMesa != null && numeroMesa > 0) ? "Mesa " + numeroMesa : tipoPedido;
        return "Comanda #" + idPedido + " (" + mesaStr + ") - " + nombreCliente;
    }
}
