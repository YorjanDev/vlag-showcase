/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.vista.modelos;

import com.mycompany.vlag.modelo.Producto;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;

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

    private final JLabel lblImagen = new JLabel(); 
    private final JLabel lblNombre = new JLabel();
    private final JLabel lblDetalle = new JLabel();
    private final JLabel lblDescripcion = new JLabel();
    private final JLabel lblPunto = new JLabel("\u25CF");

    public RendererProductos() {
        setLayout(new BorderLayout(12, 0));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        lblNombre.setFont(lblNombre.getFont().deriveFont(Font.BOLD, 14f));
        lblDetalle.setFont(lblDetalle.getFont().deriveFont(Font.PLAIN, 12f));
        lblDetalle.setForeground(COLOR_TEXTO_SECUNDARIO);

        lblDescripcion.setFont(lblDescripcion.getFont().deriveFont(Font.PLAIN, 12f));
        lblDescripcion.setForeground(new Color(150, 150, 150));
        
        lblPunto.setFont(new Font("SansSerif", Font.PLAIN, 18));

        lblImagen.setPreferredSize(new Dimension(70, 70));
        lblImagen.setHorizontalAlignment(SwingConstants.CENTER);
        lblImagen.setBorder(BorderFactory.createLineBorder(new Color(210, 210, 210)));
        lblImagen.setOpaque(true);
        lblImagen.setBackground(new Color(245, 245, 245));
        
       JPanel panelTexto = new JPanel(new GridBagLayout());
        panelTexto.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 2, 0);
        panelTexto.add(lblNombre, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 2, 0);
        panelTexto.add(lblDetalle, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        panelTexto.add(lblDescripcion, gbc);

        add(lblImagen, BorderLayout.WEST);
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

            String desc = producto.getDescripcion();
            if (desc != null && !desc.trim().isEmpty()) {
                lblDescripcion.setText(desc);
            } else {
                lblDescripcion.setText("Sin descripción");
            }
            boolean activo = Producto.ESTADO_ACTIVO.equalsIgnoreCase(producto.getEstado());
            lblPunto.setForeground(activo ? COLOR_ACTIVO : COLOR_INACTIVO);
            
            String rutaImagen = producto.getImagen();
            if (rutaImagen != null && !rutaImagen.trim().isEmpty()) {
                File archivo = new File(rutaImagen);
                if (archivo.exists()) {
                    ImageIcon iconoOriginal = new ImageIcon(rutaImagen);
                    Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(75, 75, Image.SCALE_SMOOTH);
                    lblImagen.setIcon(new ImageIcon(imagenEscalada));
                    lblImagen.setText("");
                } else {
                    lblImagen.setIcon(null);
                    lblImagen.setText("Sin foto");
                }
            } else {
                lblImagen.setIcon(null);
                lblImagen.setText("Sin foto");
            }
            
         
            
        } else {
            lblNombre.setText("");
            lblDetalle.setText("");
            lblDescripcion.setText("");
            lblImagen.setIcon(null);
            lblImagen.setText("");
        }

        if (seleccionado) {
            lblNombre.setForeground(Color.WHITE);
            lblDetalle.setForeground(new Color(225, 235, 255));
            lblDescripcion.setForeground(new Color(210, 225, 255));
        } else {
            lblNombre.setForeground(Color.BLACK);
            lblDetalle.setForeground(COLOR_TEXTO_SECUNDARIO);
            lblDescripcion.setForeground(new Color(150, 150, 150));
        }

        setOpaque(true);
        setBackground(seleccionado ? lista.getSelectionBackground() : lista.getBackground());
        return this;
    }
}
