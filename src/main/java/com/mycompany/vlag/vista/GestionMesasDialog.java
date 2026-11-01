/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.vista;

import java.awt.Frame;
import javax.swing.JDialog;

/**
 * Diálogo contenedor para el panel visual {@link GestionMesasPanel}.
 * Mantiene compatibilidad con las llamadas desde los paneles y ventanas de comandas.
 * 
 * @author VLAG Team
 */
public class GestionMesasDialog extends JDialog {

    private final GestionMesasPanel panelMesas;

    public GestionMesasDialog(Frame parent, boolean modal) {
        this(parent, modal, null);
    }

    public GestionMesasDialog(Frame parent, boolean modal, Runnable onCambio) {
        super(parent, modal);
        setTitle("VLAG - Gestión y Unión de Mesas");
        this.panelMesas = new GestionMesasPanel(onCambio);
        setContentPane(panelMesas);
        pack();
        setLocationRelativeTo(parent);
    }

    public GestionMesasPanel getPanelMesas() {
        return panelMesas;
    }
}
