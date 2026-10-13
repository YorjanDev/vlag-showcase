/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.vista.modelos;

import com.mycompany.vlag.modelo.Usuario;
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
 * Pinta cada fila de la lista de empleados con el estilo de la maqueta:
 * nombre en negrita, rol debajo y punto de estado (verde = Activo,
 * rojo = Inactivo). Es lógica de presentación de filas, no una pantalla;
 * por naturaleza no puede diseñarse en el GUI Builder.
 *
 * @author Neyris Añez, José González, Robinson Leon, Yorjan Varela
 */
public class RendererEmpleados extends JPanel implements ListCellRenderer<Usuario> {

    private static final Color COLOR_ACTIVO = new Color(46, 160, 67);
    private static final Color COLOR_INACTIVO = new Color(214, 69, 65);
    private static final Color COLOR_TEXTO_SECUNDARIO = new Color(120, 120, 120);

    private final JLabel lblNombre = new JLabel();
    private final JLabel lblRol = new JLabel();
    private final JLabel lblPunto = new JLabel("\u25CF");

    public RendererEmpleados() {
        setLayout(new BorderLayout(8, 0));
        setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        lblNombre.setFont(lblNombre.getFont().deriveFont(Font.BOLD, 14f));
        lblRol.setFont(lblRol.getFont().deriveFont(Font.PLAIN, 12f));
        lblRol.setForeground(COLOR_TEXTO_SECUNDARIO);

        lblPunto.setFont(new Font("SansSerif", Font.PLAIN, 18));

        JPanel panelTexto = new JPanel(new BorderLayout(0, 2));
        panelTexto.setOpaque(false);
        panelTexto.add(lblNombre, BorderLayout.NORTH);
        panelTexto.add(lblRol, BorderLayout.SOUTH);

        add(panelTexto, BorderLayout.CENTER);
        add(lblPunto, BorderLayout.EAST);
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends Usuario> lista, Usuario empleado,
            int indice, boolean seleccionado, boolean enfocado) {

        if (empleado != null) {
            lblNombre.setText(empleado.getNombre());
            lblRol.setText(empleado.getRol());
            boolean activo = "Activo".equalsIgnoreCase(empleado.getEstado());
            lblPunto.setForeground(activo ? COLOR_ACTIVO : COLOR_INACTIVO);
        } else {
            lblNombre.setText("");
            lblRol.setText("");
        }

        if (seleccionado) {
            lblNombre.setForeground(Color.WHITE);
            lblRol.setForeground(new Color(225, 235, 255));
        } else {
            lblNombre.setForeground(Color.BLACK);
            lblRol.setForeground(COLOR_TEXTO_SECUNDARIO);
        }

        setOpaque(true);
        setBackground(seleccionado ? lista.getSelectionBackground() : lista.getBackground());
        return this;
    }
}
