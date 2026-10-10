/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.vista.modelos;

import com.mycompany.vlag.modelo.Usuario;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 * Modelo de tabla (solo datos, sin construcción visual) para listar
 * empleados en la Gestión de Empleados.
 *
 * @author Neyris Añez, José González, Robinson Leon, Yorjan Varela
 */
public class EmpleadoTableModel extends AbstractTableModel {

    private final String[] columnas = {"Cédula", "Nombre", "Teléfono", "Usuario", "Rol", "Estado"};
    private List<Usuario> empleados;

    public EmpleadoTableModel() {
        this.empleados = new ArrayList<>();
    }

    public EmpleadoTableModel(List<Usuario> empleados) {
        setEmpleados(empleados);
    }

    public void setEmpleados(List<Usuario> empleados) {
        this.empleados = (empleados != null) ? empleados : new ArrayList<>();
        fireTableDataChanged();
    }

    public Usuario getEmpleadoEn(int fila) {
        if (fila < 0 || fila >= empleados.size()) {
            return null;
        }
        return empleados.get(fila);
    }

    @Override
    public int getRowCount() {
        return empleados.size();
    }

    @Override
    public int getColumnCount() {
        return columnas.length;
    }

    @Override
    public String getColumnName(int column) {
        return columnas[column];
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Usuario empleado = empleados.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return empleado.getCedulaEmpleado();
            case 1:
                return empleado.getNombre();
            case 2:
                return empleado.getTelefono();
            case 3:
                return empleado.getUsuario();
            case 4:
                return empleado.getRol();
            case 5:
                return empleado.getEstado();
            default:
                return null;
        }
    }
}
