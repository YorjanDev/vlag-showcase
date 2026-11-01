/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.vista;

import com.mycompany.vlag.modelo.Cliente;
import java.awt.Frame;
import javax.swing.JDialog;

/**
 * Diálogo contenedor para el panel visual {@link GestionClientesPanel}.
 * Mantiene compatibilidad con las invocaciones desde los paneles y ventanas de comandas.
 * 
 * @author VLAG Team
 */
public class GestionClientesDialog extends JDialog {

    private final GestionClientesPanel panelClientes;

    public GestionClientesDialog(Frame parent, boolean modal) {
        this(parent, modal, null, null, null);
    }

    public GestionClientesDialog(Frame parent, boolean modal, Cliente clienteInicial) {
        this(parent, modal, clienteInicial, null, null);
    }

    public GestionClientesDialog(Frame parent, boolean modal, Cliente clienteInicial, String cedulaSugerida) {
        this(parent, modal, clienteInicial, cedulaSugerida, null);
    }

    public GestionClientesDialog(Frame parent, boolean modal, Cliente clienteInicial, String cedulaSugerida, Runnable onCambio) {
        super(parent, modal);
        setTitle("VLAG - Modificar o Borrar Cliente");
        this.panelClientes = new GestionClientesPanel(clienteInicial, onCambio);
        setContentPane(panelClientes);
        pack();
        setLocationRelativeTo(parent);
    }

    public Cliente getClienteSeleccionado() {
        return panelClientes.getClienteSeleccionado();
    }

    public GestionClientesPanel getPanelClientes() {
        return panelClientes;
    }
}
