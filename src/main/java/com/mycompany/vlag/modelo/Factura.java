package com.mycompany.vlag.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Modelo de factura
 */
public class Factura {

    private int idFactura;
    private int idPedido;
    private int idTasa;
    private LocalDateTime fechaPago;
    private BigDecimal totalUsd;
    private BigDecimal totalBs;
    private String metodoPago;
    private String estadoPago;

    // Datos complementarios de cliente y mesa
    private String nombreCliente;
    private String cedulaCliente;
    private Integer numeroMesa;
    private BigDecimal valorTasaBcv;

    public Factura() {
    }

    public Factura(int idPedido, int idTasa, BigDecimal totalUsd, BigDecimal totalBs, String metodoPago) {
        this.idPedido = idPedido;
        this.idTasa = idTasa;
        this.totalUsd = totalUsd;
        this.totalBs = totalBs;
        this.metodoPago = metodoPago;
        this.estadoPago = "Pagado";
    }

    public Factura(int idFactura, int idPedido, int idTasa, LocalDateTime fechaPago, 
                   BigDecimal totalUsd, BigDecimal totalBs, String metodoPago, String estadoPago) {
        this.idFactura = idFactura;
        this.idPedido = idPedido;
        this.idTasa = idTasa;
        this.fechaPago = fechaPago;
        this.totalUsd = totalUsd;
        this.totalBs = totalBs;
        this.metodoPago = metodoPago;
        this.estadoPago = estadoPago;
    }

    public int getIdFactura() {
        return idFactura;
    }

    public void setIdFactura(int idFactura) {
        this.idFactura = idFactura;
    }

    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public int getIdTasa() {
        return idTasa;
    }

    public void setIdTasa(int idTasa) {
        this.idTasa = idTasa;
    }

    public LocalDateTime getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(LocalDateTime fechaPago) {
        this.fechaPago = fechaPago;
    }

    public BigDecimal getTotalUsd() {
        return totalUsd;
    }

    public void setTotalUsd(BigDecimal totalUsd) {
        this.totalUsd = totalUsd;
    }

    public BigDecimal getTotalBs() {
        return totalBs;
    }

    public void setTotalBs(BigDecimal totalBs) {
        this.totalBs = totalBs;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public String getEstadoPago() {
        return estadoPago;
    }

    public void setEstadoPago(String estadoPago) {
        this.estadoPago = estadoPago;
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

    public Integer getNumeroMesa() {
        return numeroMesa;
    }

    public void setNumeroMesa(Integer numeroMesa) {
        this.numeroMesa = numeroMesa;
    }

    public BigDecimal getValorTasaBcv() {
        return valorTasaBcv;
    }

    public void setValorTasaBcv(BigDecimal valorTasaBcv) {
        this.valorTasaBcv = valorTasaBcv;
    }

    @Override
    public String toString() {
        return "Factura{" +
                "idFactura=" + idFactura +
                ", idPedido=" + idPedido +
                ", totalUsd=" + totalUsd +
                ", totalBs=" + totalBs +
                ", metodoPago='" + metodoPago + '\'' +
                ", estadoPago='" + estadoPago + '\'' +
                '}';
    }
}
