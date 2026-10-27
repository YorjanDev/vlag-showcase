package com.mycompany.vlag.modelo.reporte;

import java.math.BigDecimal;

/**
 * Resumen de facturas agrupadas por metodo de pago.
 *
 * @author Yorko
 */
public class VentaPorMetodoPagoDTO {

    private String metodoPago;
    private Integer cantidadFacturas;
    private BigDecimal totalUsd;
    private BigDecimal totalBs;

    public VentaPorMetodoPagoDTO() {
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public Integer getCantidadFacturas() {
        return cantidadFacturas;
    }

    public void setCantidadFacturas(Integer cantidadFacturas) {
        this.cantidadFacturas = cantidadFacturas;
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
}
