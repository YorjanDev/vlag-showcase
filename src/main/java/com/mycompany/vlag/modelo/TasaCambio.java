package com.mycompany.vlag.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Modelo de tasa de cambio
 */
public class TasaCambio {
    private int idTasa;
    private BigDecimal valorBsPorUsd;
    private LocalDateTime fechaActualizacion;

    public TasaCambio() {
    }

    public TasaCambio(BigDecimal valorBsPorUsd) {
        this.valorBsPorUsd = valorBsPorUsd;
    }

    public TasaCambio(int idTasa, BigDecimal valorBsPorUsd, LocalDateTime fechaActualizacion) {
        this.idTasa = idTasa;
        this.valorBsPorUsd = valorBsPorUsd;
        this.fechaActualizacion = fechaActualizacion;
    }

    public int getIdTasa() {
        return idTasa;
    }

    public void setIdTasa(int idTasa) {
        this.idTasa = idTasa;
    }

    public BigDecimal getValorBsPorUsd() {
        return valorBsPorUsd;
    }

    public void setValorBsPorUsd(BigDecimal valorBsPorUsd) {
        this.valorBsPorUsd = valorBsPorUsd;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    @Override
    public String toString() {
        return "TasaCambio{" +
                "idTasa=" + idTasa +
                ", valorBsPorUsd=" + valorBsPorUsd +
                ", fechaActualizacion=" + fechaActualizacion +
                '}';
    }
}
