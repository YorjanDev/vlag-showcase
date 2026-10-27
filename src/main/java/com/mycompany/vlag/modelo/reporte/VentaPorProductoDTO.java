package com.mycompany.vlag.modelo.reporte;

import java.math.BigDecimal;

/**
 * Detalle de productos vendidos dentro del rango de fechas.
 *
 * @author Yorko
 */
public class VentaPorProductoDTO {

    private Integer idProducto;
    private String nombreProducto;
    private String nombreCategoria;
    private Integer cantidadVendida;
    private BigDecimal precioUnitarioUsd;
    private BigDecimal totalUsd;

    public VentaPorProductoDTO() {
    }

    public Integer getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Integer idProducto) {
        this.idProducto = idProducto;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public String getNombreCategoria() {
        return nombreCategoria;
    }

    public void setNombreCategoria(String nombreCategoria) {
        this.nombreCategoria = nombreCategoria;
    }

    public Integer getCantidadVendida() {
        return cantidadVendida;
    }

    public void setCantidadVendida(Integer cantidadVendida) {
        this.cantidadVendida = cantidadVendida;
    }

    public BigDecimal getPrecioUnitarioUsd() {
        return precioUnitarioUsd;
    }

    public void setPrecioUnitarioUsd(BigDecimal precioUnitarioUsd) {
        this.precioUnitarioUsd = precioUnitarioUsd;
    }

    public BigDecimal getTotalUsd() {
        return totalUsd;
    }

    public void setTotalUsd(BigDecimal totalUsd) {
        this.totalUsd = totalUsd;
    }
}
