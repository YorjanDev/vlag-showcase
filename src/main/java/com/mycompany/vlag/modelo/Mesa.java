/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Modelo de Mesa para el restaurante Vegalia.
 * Soporta capacidad personalizable libremente y unión dinámica de mesas.
 * 
 * @author VLAG Team
 */
public class Mesa {
    private int idMesa;
    private int numeroMesa;
    private int capacidad;
    private String estado; 
    private String codigoQr;
    private Integer idMesaPadre; // ID de la mesa a la que está unida, o null si es independiente/principal
    private List<Mesa> mesasUnidas; // Lista de mesas secundarias unidas a esta mesa principal

    public Mesa() {
        this.mesasUnidas = new ArrayList<>();
    }

    public Mesa(int idMesa, int numeroMesa, int capacidad, String estado, String codigoQr) {
        this();
        this.idMesa = idMesa;
        this.numeroMesa = numeroMesa;
        this.capacidad = capacidad;
        this.estado = estado;
        this.codigoQr = codigoQr;
    }

    public int getIdMesa() {
        return idMesa;
    }

    public void setIdMesa(int idMesa) {
        this.idMesa = idMesa;
    }

    public int getNumeroMesa() {
        return numeroMesa;
    }

    public void setNumeroMesa(int numeroMesa) {
        this.numeroMesa = numeroMesa;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(int capacidad) {
        this.capacidad = capacidad;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getCodigoQr() {
        return codigoQr;
    }

    public void setCodigoQr(String codigoQr) {
        this.codigoQr = codigoQr;
    }

    public Integer getIdMesaPadre() {
        return idMesaPadre;
    }

    public void setIdMesaPadre(Integer idMesaPadre) {
        this.idMesaPadre = idMesaPadre;
    }

    public List<Mesa> getMesasUnidas() {
        if (mesasUnidas == null) {
            mesasUnidas = new ArrayList<>();
        }
        return mesasUnidas;
    }

    public void setMesasUnidas(List<Mesa> mesasUnidas) {
        this.mesasUnidas = mesasUnidas != null ? mesasUnidas : new ArrayList<>();
    }

    public boolean tieneMesasUnidas() {
        return mesasUnidas != null && !mesasUnidas.isEmpty();
    }

    public boolean estaUnidaAotra() {
        return idMesaPadre != null && idMesaPadre > 0;
    }

    /**
     * Calcula la capacidad total sumando la capacidad de esta mesa más la capacidad
     * de todas las mesas unidas.
     * Ejemplo: Mesa 1 (4 puestos) + Mesa 2 (4 puestos) = 8 puestos totales.
     */
    public int getCapacidadTotal() {
        int total = this.capacidad;
        if (mesasUnidas != null) {
            for (Mesa m : mesasUnidas) {
                total += m.getCapacidad();
            }
        }
        return total;
    }

    /**
     * Devuelve una descripción legible de las uniones.
     */
    public String getDetalleUniones() {
        if (!tieneMesasUnidas()) {
            return "";
        }
        StringBuilder sb = new StringBuilder("Mesa ").append(numeroMesa);
        for (Mesa m : mesasUnidas) {
            sb.append(" + Mesa ").append(m.getNumeroMesa());
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Mesa other = (Mesa) obj;
        return this.idMesa == other.idMesa;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(idMesa);
    }

    @Override
    public String toString() {
        if (tieneMesasUnidas()) {
            StringBuilder sb = new StringBuilder("Mesa ").append(numeroMesa).append(" [+");
            for (int i = 0; i < mesasUnidas.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append("Mesa ").append(mesasUnidas.get(i).getNumeroMesa());
            }
            sb.append("] (").append(getCapacidadTotal()).append(" puestos) - ").append(estado);
            return sb.toString();
        }
        return "Mesa " + numeroMesa + " (" + capacidad + " puestos) - " + estado;
    }
}
