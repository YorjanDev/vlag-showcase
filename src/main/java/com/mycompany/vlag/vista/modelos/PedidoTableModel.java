/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.vista.modelos;

/**
 *
 * @author cj
 */
import com.mycompany.vlag.modelo.Pedido;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

public class PedidoTableModel extends AbstractTableModel {
    private final String[] columnas = {"ID", "Tipo", "Mesa", "Cliente", "Mesero", "Fecha / Hora", "Estado"};
    private final DateTimeFormatter formateadorFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private List<Pedido> pedidos;
    public PedidoTableModel() {
        this.pedidos = new ArrayList<>();
    }
    public void setPedidos(List<Pedido> pedidos) {
        this.pedidos = (pedidos != null) ? pedidos : new ArrayList<>();
        fireTableDataChanged();
    }
    public List<Pedido> getPedidos() {
        return pedidos;
    }
    public Pedido getPedidoEn(int fila) {
        if (fila >= 0 && fila < pedidos.size()) {
            return pedidos.get(fila);
        }
        return null;
    }
    @Override
    public int getRowCount() {
        return pedidos.size();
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
        Pedido p = pedidos.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return "#" + p.getIdPedido();
            case 1:
                return p.getTipoPedido();
            case 2:
                return (p.getNumeroMesa() != null) ? "Mesa " + p.getNumeroMesa() : "N/A";
            case 3:
                return (p.getNombreCliente() != null) ? p.getNombreCliente() : "Cliente #" + p.getIdCliente();
            case 4:
                return (p.getNombreEmpleado() != null) ? p.getNombreEmpleado() : "Mesero #" + p.getIdEmpleado();
            case 5:
                return (p.getFechaHora() != null) ? p.getFechaHora().format(formateadorFecha) : "-";
            case 6:
                return p.getEstado();
            default:
                return null;
        }
    }
}
