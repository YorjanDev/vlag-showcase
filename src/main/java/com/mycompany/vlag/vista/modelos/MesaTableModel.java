/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.vista.modelos;

import com.mycompany.vlag.modelo.Mesa;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 * Modelo de tabla para la visualización y gestión dinámica de mesas en VLAG.
 * Proporciona soporte para ver capacidad base, mesas unidas, puestos totales y estado.
 * 
 * @author VLAG Team
 */
public class MesaTableModel extends AbstractTableModel {

    private final String[] columnas = {
        "N° Mesa",
        "Puestos Base",
        "Mesas Unidas",
        "Puestos Totales",
        "Estado"
    };

    private List<Mesa> mesas;

    public MesaTableModel() {
        this.mesas = new ArrayList<>();
    }

    public void setMesas(List<Mesa> mesas) {
        this.mesas = (mesas != null) ? new ArrayList<>(mesas) : new ArrayList<>();
        fireTableDataChanged();
    }

    public List<Mesa> getMesas() {
        return mesas;
    }

    public Mesa getMesaAt(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < mesas.size()) {
            return mesas.get(rowIndex);
        }
        return null;
    }

    @Override
    public int getRowCount() {
        return mesas.size();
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
        if (columnIndex == 0 || columnIndex == 1 || columnIndex == 3) {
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
        if (rowIndex < 0 || rowIndex >= mesas.size()) {
            return null;
        }
        Mesa m = mesas.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return m.getIdMesa();
            case 1:
                return m.getCapacidad();
            case 2:
                if (m.getIdMesaPadre() != null) {
                    return "(Unida a Mesa " + m.getIdMesaPadre() + ")";
                }
                if (m.getMesasUnidas() != null && !m.getMesasUnidas().isEmpty()) {
                    return m.getDetalleUniones();
                }
                return "-";
            case 3:
                return m.getCapacidadTotal();
            case 4:
                return m.getEstado();
            default:
                return null;
        }
    }
}
