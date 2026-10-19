/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.vista.modelos;

/**
 *
 * @author cj
 */
import com.mycompany.vlag.modelo.DetallePedido;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

public class DetallePedidoTableModel extends AbstractTableModel {
    private final String[] columnas = {"Producto", "Cantidad", "Precio Unit. ($)", "Subtotal ($)", "Notas"};
    private List<DetallePedido> detalles;
    public DetallePedidoTableModel() {
        this.detalles = new ArrayList<>();
    }
    public void setDetalles(List<DetallePedido> detalles) {
        this.detalles = (detalles != null) ? detalles : new ArrayList<>();
        fireTableDataChanged();
    }
    public List<DetallePedido> getDetalles() {
        return detalles;
    }
    public void agregarDetalle(DetallePedido detalle) {
        if (detalle != null) {
            this.detalles.add(detalle);
            int fila = this.detalles.size() - 1;
            fireTableRowsInserted(fila, fila);
        }
    }
    public void eliminarDetalle(int fila) {
        if (fila >= 0 && fila < detalles.size()) {
            this.detalles.remove(fila);
            fireTableRowsDeleted(fila, fila);
        }
    }
    public void limpiar() {
        this.detalles.clear();
        fireTableDataChanged();
    }
    public DetallePedido getDetalleEn(int fila) {
        if (fila >= 0 && fila < detalles.size()) {
            return detalles.get(fila);
        }
        return null;
    }
    public BigDecimal calcularTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (DetallePedido d : detalles) {
            total = total.add(d.getSubtotalUsd());
        }
        return total;
    }
    @Override
    public int getRowCount() {
        return detalles.size();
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
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }
    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        DetallePedido d = detalles.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return d.getNombreProducto();
            case 1:
                return d.getCantidad();
            case 2:
                return "$" + d.getPrecioUnitarioUsd();
            case 3:
                return "$" + d.getSubtotalUsd();
            case 4:
                return (d.getNotas() != null && !d.getNotas().trim().isEmpty()) ? d.getNotas() : "-";
            default:
                return null;
        }
    }
}
