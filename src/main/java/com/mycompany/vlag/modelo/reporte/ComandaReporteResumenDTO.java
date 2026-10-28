package com.mycompany.vlag.modelo.reporte;

/**
 * Resumen volumetrico para el reporte de comandas.
 */
public class ComandaReporteResumenDTO {

    private int totalComandas;
    private int comandasCompletadas;
    private int comandasCanceladas;

    public int getTotalComandas() {
        return totalComandas;
    }

    public void setTotalComandas(int totalComandas) {
        this.totalComandas = totalComandas;
    }

    public int getComandasCompletadas() {
        return comandasCompletadas;
    }

    public void setComandasCompletadas(int comandasCompletadas) {
        this.comandasCompletadas = comandasCompletadas;
    }

    public int getComandasCanceladas() {
        return comandasCanceladas;
    }

    public void setComandasCanceladas(int comandasCanceladas) {
        this.comandasCanceladas = comandasCanceladas;
    }
}
