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
    private final String[] columnas = {"ID", "Tipo", "Mesa", "Cliente", "Atendido por", "Hora", "Estado"};
    private final DateTimeFormatter formateadorFecha = DateTimeFormatter.ofPattern("dd/MM HH:mm");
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
                return (p.getNumeroMesa() != null && p.getNumeroMesa() > 0) ? "Mesa " + p.getNumeroMesa() : "Mostrador";
            case 3:
                return (p.getNombreCliente() != null) ? p.getNombreCliente() : "Cliente #" + p.getIdCliente();
            case 4:
                return (p.getNombreEmpleado() != null) ? p.getNombreEmpleado() : "Personal #" + p.getIdEmpleado();
            case 5:
                return (p.getFechaHora() != null) ? p.getFechaHora().format(formateadorFecha) : "-";
            case 6:
                String estado = p.getEstado();
                if ("Pendiente".equalsIgnoreCase(estado)) return "🟡 Pendiente";
                if ("En Preparación".equalsIgnoreCase(estado)) return "🔵 En Cocina";
                if ("Listo".equalsIgnoreCase(estado)) return "🟢 ¡Listo!";
                if ("Entregado".equalsIgnoreCase(estado)) return "⚪ Entregado";
                if ("Cancelado".equalsIgnoreCase(estado)) return "🔴 Cancelado";
                return estado != null ? estado : "Pendiente";
            default:
                return null;
        }
    }
}
