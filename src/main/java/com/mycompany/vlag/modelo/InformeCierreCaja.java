package com.mycompany.vlag.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/**
 * Modelo para el reporte consolidado de cierre de caja diario.
 * Requerimiento 2.2.4.5: Cierre de Caja e Informe Diario de Ventas.
 * 
 * @author Robinson Leon
 */
public class InformeCierreCaja {

    private LocalDate fecha;
    private BigDecimal fondoInicialUsd;
    private Map<String, BigDecimal[]> ventasPorMetodo;
    private BigDecimal totalVentasUsd;
    private BigDecimal totalVentasBs;
    private BigDecimal ivaRecaudadoUsd;
    private BigDecimal saldoFinalCajaUsd;
    private java.util.List<Factura> facturasDelDia;

    public InformeCierreCaja() {
    }

    public InformeCierreCaja(LocalDate fecha, BigDecimal fondoInicialUsd, 
                             Map<String, BigDecimal[]> ventasPorMetodo, 
                             BigDecimal totalVentasUsd, BigDecimal totalVentasBs, 
                             BigDecimal ivaRecaudadoUsd, BigDecimal saldoFinalCajaUsd) {
        this.fecha = fecha;
        this.fondoInicialUsd = fondoInicialUsd;
        this.ventasPorMetodo = ventasPorMetodo;
        this.totalVentasUsd = totalVentasUsd;
        this.totalVentasBs = totalVentasBs;
        this.ivaRecaudadoUsd = ivaRecaudadoUsd;
        this.saldoFinalCajaUsd = saldoFinalCajaUsd;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public BigDecimal getFondoInicialUsd() {
        return fondoInicialUsd;
    }

    public void setFondoInicialUsd(BigDecimal fondoInicialUsd) {
        this.fondoInicialUsd = fondoInicialUsd;
    }

    public Map<String, BigDecimal[]> getVentasPorMetodo() {
        return ventasPorMetodo;
    }

    public void setVentasPorMetodo(Map<String, BigDecimal[]> ventasPorMetodo) {
        this.ventasPorMetodo = ventasPorMetodo;
    }

    public BigDecimal getTotalVentasUsd() {
        return totalVentasUsd;
    }

    public void setTotalVentasUsd(BigDecimal totalVentasUsd) {
        this.totalVentasUsd = totalVentasUsd;
    }

    public BigDecimal getTotalVentasBs() {
        return totalVentasBs;
    }

    public void setTotalVentasBs(BigDecimal totalVentasBs) {
        this.totalVentasBs = totalVentasBs;
    }

    public BigDecimal getIvaRecaudadoUsd() {
        return ivaRecaudadoUsd;
    }

    public void setIvaRecaudadoUsd(BigDecimal ivaRecaudadoUsd) {
        this.ivaRecaudadoUsd = ivaRecaudadoUsd;
    }

    public BigDecimal getSaldoFinalCajaUsd() {
        return saldoFinalCajaUsd;
    }

    public void setSaldoFinalCajaUsd(BigDecimal saldoFinalCajaUsd) {
        this.saldoFinalCajaUsd = saldoFinalCajaUsd;
    }

    public java.util.List<Factura> getFacturasDelDia() {
        return facturasDelDia;
    }

    public void setFacturasDelDia(java.util.List<Factura> facturasDelDia) {
        this.facturasDelDia = facturasDelDia;
    }
}
