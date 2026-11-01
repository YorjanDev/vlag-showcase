/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.vista.modelos;

import com.mycompany.vlag.modelo.Cliente;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 * Modelo de tabla para la visualización de clientes en los componentes visuales de VLAG.
 * 
 * @author VLAG Team
 */
public class ClienteTableModel extends AbstractTableModel {

    private final String[] columnas = {"ID", "Cédula", "Nombre y Apellido", "Tipo"};
    private List<Cliente> clientes;

    public ClienteTableModel() {
        this.clientes = new ArrayList<>();
    }

    public void setClientes(List<Cliente> clientes) {
        this.clientes = (clientes != null) ? new ArrayList<>(clientes) : new ArrayList<>();
        fireTableDataChanged();
    }

    public List<Cliente> getClientes() {
        return clientes;
    }

    public Cliente getClienteAt(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < clientes.size()) {
            return clientes.get(rowIndex);
        }
        return null;
    }

    @Override
    public int getRowCount() {
        return clientes.size();
    }

    @Override
    public int getColumnCount() {
        return columnas.length;
    }

    @Override
    public String getColumnName(int columnIndex) {
        return columnas[columnIndex];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        if (columnIndex == 0) {
            return Integer.class;
        }
        return String.class;
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex < 0 || rowIndex >= clientes.size()) {
            return null;
        }
        Cliente c = clientes.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return c.getIdCliente();
            case 1:
                return c.getCedula();
            case 2:
                return c.getNombre();
            case 3:
                boolean esRapido = "0".equals(c.getCedula()) || 
                                   (c.getNombre() != null && (c.getNombre().toLowerCase().contains("cliente r") || c.getNombre().toLowerCase().contains("consumidor")));
                return esRapido ? "Cliente Rápido" : "Registrado";
            default:
                return null;
        }
    }
}
