package com.mycompany.vlag.modelo.reporte;

import java.math.BigDecimal;

/**
 * Totales de facturacion agrupados por empleado que cobro.
 *
 * @author Yorko
 */
public class VentaPorCajeroDTO {

    private Integer idEmpleado;
    private String nombreCajero;
    private Integer cantidadFacturas;
    private BigDecimal totalUsd;
    private BigDecimal totalBs;

    public VentaPorCajeroDTO() {
    }

    public Integer getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(Integer idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public String getNombreCajero() {
        return nombreCajero;
    }

    public void setNombreCajero(String nombreCajero) {
        this.nombreCajero = nombreCajero;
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
