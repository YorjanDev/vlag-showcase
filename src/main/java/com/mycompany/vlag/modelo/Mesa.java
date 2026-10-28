/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.modelo;

/**
 *
 * @author cj
 */
public class Mesa {
    private int idMesa;
    private int numeroMesa;
    private int capacidad;
    private String estado; 
    private String codigoQr;
   
    public Mesa() {
    }
   
    public Mesa(int idMesa, int numeroMesa, int capacidad, String estado, String codigoQr) {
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
        return "Mesa " + numeroMesa + " (Cap: " + capacidad + ") - " + estado;
    }
    
}
