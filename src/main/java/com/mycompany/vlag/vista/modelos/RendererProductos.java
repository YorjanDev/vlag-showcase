/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.vista.modelos;

import com.mycompany.vlag.modelo.Producto;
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
 * Pinta cada fila de la lista de productos: nombre en negrita, categoría y
 * precio en USD debajo, y punto de estado (verde = Activo, rojo = Inactivo).
 * Es lógica de presentación de filas, no una pantalla.
 *
 * @author Yorko
 */
public class RendererProductos extends JPanel implements ListCellRenderer<Producto> {

    private static final Color COLOR_ACTIVO = new Color(46, 160, 67);
    private static final Color COLOR_INACTIVO = new Color(214, 69, 65);
    private static final Color COLOR_TEXTO_SECUNDARIO = new Color(120, 120, 120);

    private final JLabel lblNombre = new JLabel();
    private final JLabel lblDetalle = new JLabel();
    private final JLabel lblPunto = new JLabel("\u25CF");

    public RendererProductos() {
        setLayout(new BorderLayout(8, 0));
        setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        lblNombre.setFont(lblNombre.getFont().deriveFont(Font.BOLD, 14f));
        lblDetalle.setFont(lblDetalle.getFont().deriveFont(Font.PLAIN, 12f));
        lblDetalle.setForeground(COLOR_TEXTO_SECUNDARIO);

        lblPunto.setFont(new Font("SansSerif", Font.PLAIN, 18));

        JPanel panelTexto = new JPanel(new BorderLayout(0, 2));
        panelTexto.setOpaque(false);
        panelTexto.add(lblNombre, BorderLayout.NORTH);
        panelTexto.add(lblDetalle, BorderLayout.SOUTH);

        add(panelTexto, BorderLayout.CENTER);
        add(lblPunto, BorderLayout.EAST);
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends Producto> lista, Producto producto,
            int indice, boolean seleccionado, boolean enfocado) {

        if (producto != null) {
            lblNombre.setText(producto.getNombre());

            String categoria = producto.getNombreCategoria() != null
                    ? producto.getNombreCategoria() : "Sin categoría";
            String precio = producto.getPrecioUsd() != null
                    ? "$ " + producto.getPrecioUsd().toPlainString() : "$ 0.00";
            lblDetalle.setText(categoria + "  ·  " + precio);

            boolean activo = Producto.ESTADO_ACTIVO.equalsIgnoreCase(producto.getEstado());
            lblPunto.setForeground(activo ? COLOR_ACTIVO : COLOR_INACTIVO);
        } else {
            lblNombre.setText("");
            lblDetalle.setText("");
        }

        if (seleccionado) {
            lblNombre.setForeground(Color.WHITE);
            lblDetalle.setForeground(new Color(225, 235, 255));
        } else {
            lblNombre.setForeground(Color.BLACK);
            lblDetalle.setForeground(COLOR_TEXTO_SECUNDARIO);
        }

        setOpaque(true);
        setBackground(seleccionado ? lista.getSelectionBackground() : lista.getBackground());
        return this;
    }
}
