/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.vista.modelos;

import com.mycompany.vlag.modelo.Mesa;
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
 * Renderer visual para listas de Mesas en Vegalia.
 * Muestra el número de mesa, capacidad total de puestos y estado de unión.
 * 
 * @author VLAG Team
 */
public class RendererMesas extends JPanel implements ListCellRenderer<Mesa> {

    private static final Color COLOR_NAVY = new Color(27, 56, 134);
    private static final Color COLOR_SELECCION = new Color(230, 240, 255);
    private static final Color COLOR_BORDE_SELECCION = new Color(44, 108, 217);
    private static final Color COLOR_VERDE_LIBRE = new Color(34, 139, 34);
    private static final Color COLOR_ROJO_OCUPADA = new Color(200, 35, 35);
    private static final Color COLOR_AZUL_UNIDA = new Color(30, 100, 200);

    private final JLabel lblIcono;
    private final JLabel lblTitulo;
    private final JLabel lblDetalle;
    private final JLabel lblEstado;

    public RendererMesas() {
        setLayout(new BorderLayout(10, 0));
        setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        lblIcono = new JLabel("🪑");
        lblIcono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));

        JPanel panelCentro = new JPanel(new BorderLayout(0, 2));
        panelCentro.setOpaque(false);

        lblTitulo = new JLabel();
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitulo.setForeground(COLOR_NAVY);

        lblDetalle = new JLabel();
        lblDetalle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblDetalle.setForeground(new Color(100, 110, 125));

        panelCentro.add(lblTitulo, BorderLayout.NORTH);
        panelCentro.add(lblDetalle, BorderLayout.SOUTH);

        lblEstado = new JLabel();
        lblEstado.setFont(new Font("Segoe UI", Font.BOLD, 12));

        add(lblIcono, BorderLayout.WEST);
        add(panelCentro, BorderLayout.CENTER);
        add(lblEstado, BorderLayout.EAST);
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends Mesa> list, Mesa mesa, int index,
                                                  boolean isSelected, boolean cellHasFocus) {
        if (mesa != null) {
            int capTotal = mesa.getCapacidadTotal();
            if (mesa.tieneMesasUnidas()) {
                lblTitulo.setText("Mesa " + mesa.getNumeroMesa() + " — " + capTotal + " puestos (Mesa Unida)");
                lblDetalle.setText("🔗 Incluye: " + mesa.getDetalleUniones() + " [" + mesa.getCapacidad() + " base]");
            } else if (mesa.estaUnidaAotra()) {
                lblTitulo.setText("Mesa " + mesa.getNumeroMesa() + " — " + mesa.getCapacidad() + " puestos");
                lblDetalle.setText("🔗 Anexada como secundaria a Mesa #" + mesa.getIdMesaPadre());
            } else {
                lblTitulo.setText("Mesa " + mesa.getNumeroMesa() + " — " + mesa.getCapacidad() + " puestos");
                lblDetalle.setText("Mesa individual independiente");
            }

            String est = mesa.getEstado() != null ? mesa.getEstado() : "Libre";
            lblEstado.setText(est);
            if ("Libre".equalsIgnoreCase(est)) {
                lblEstado.setForeground(COLOR_VERDE_LIBRE);
            } else if ("Ocupada".equalsIgnoreCase(est)) {
                lblEstado.setForeground(COLOR_ROJO_OCUPADA);
            } else {
                lblEstado.setForeground(COLOR_AZUL_UNIDA);
            }
        } else {
            lblTitulo.setText("");
            lblDetalle.setText("");
            lblEstado.setText("");
        }

        setOpaque(true);
        if (isSelected) {
            setBackground(COLOR_SELECCION);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 3, 1, 1, COLOR_BORDE_SELECCION),
                    BorderFactory.createEmptyBorder(5, 7, 5, 9)
            ));
            lblTitulo.setForeground(COLOR_NAVY);
        } else {
            setBackground(index % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 235, 242)),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)
            ));
        }

        return this;
    }
}
