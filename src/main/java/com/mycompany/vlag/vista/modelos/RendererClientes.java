/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.vista.modelos;

import com.mycompany.vlag.modelo.Cliente;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;

/**
 * Renderer visual para elementos de la lista de clientes.
 * Muestra exclusivamente el Nombre Completo y Cédula / C.I.
 * 
 * @author VLAG Team
 */
public class RendererClientes extends JPanel implements ListCellRenderer<Cliente> {

    private static final Color COLOR_TEXTO_SECUNDARIO = new Color(110, 115, 125);
    private static final Color COLOR_NAVY = new Color(27, 56, 134);
    private static final Color COLOR_SELECCION = new Color(230, 238, 252);
    private static final Color COLOR_BORDE_SELECCION = new Color(44, 108, 217);

    private final JLabel lblNombre = new JLabel();
    private final JLabel lblCedula = new JLabel();
    private final JLabel lblIcono = new JLabel("👤 ");

    public RendererClientes() {
        setLayout(new BorderLayout(10, 0));
        setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));

        lblNombre.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblCedula.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblCedula.setForeground(COLOR_TEXTO_SECUNDARIO);

        lblIcono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        lblIcono.setForeground(COLOR_NAVY);

        JPanel panelTexto = new JPanel(new BorderLayout(0, 2));
        panelTexto.setOpaque(false);
        panelTexto.add(lblNombre, BorderLayout.NORTH);
        panelTexto.add(lblCedula, BorderLayout.SOUTH);

        add(lblIcono, BorderLayout.WEST);
        add(panelTexto, BorderLayout.CENTER);
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends Cliente> lista, Cliente cliente,
            int indice, boolean seleccionado, boolean enfocado) {

        if (cliente != null) {
            String apellido = (cliente.getApellido() != null && !cliente.getApellido().trim().isEmpty()) 
                    ? " " + cliente.getApellido().trim() : "";
            lblNombre.setText(cliente.getNombre() + apellido);

            String ci = (cliente.getCedula() != null && !cliente.getCedula().trim().isEmpty() && !"0".equals(cliente.getCedula().trim())) 
                    ? "C.I. " + cliente.getCedula().trim() : "Cliente Rápido (Sin C.I.)";

            lblCedula.setText(ci);
        } else {
            lblNombre.setText("");
            lblCedula.setText("");
        }

        setOpaque(true);
        if (seleccionado) {
            setBackground(COLOR_SELECCION);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 3, 1, 1, COLOR_BORDE_SELECCION),
                    BorderFactory.createEmptyBorder(6, 7, 6, 9)
            ));
            lblNombre.setForeground(COLOR_NAVY);
            lblCedula.setForeground(new Color(60, 80, 110));
            lblIcono.setForeground(COLOR_BORDE_SELECCION);
        } else {
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(240, 243, 248)),
                    BorderFactory.createEmptyBorder(7, 10, 7, 10)
            ));
            lblNombre.setForeground(new Color(25, 30, 40));
            lblCedula.setForeground(COLOR_TEXTO_SECUNDARIO);
            lblIcono.setForeground(COLOR_NAVY);
        }

        return this;
    }
}
