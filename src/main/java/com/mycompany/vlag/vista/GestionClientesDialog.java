/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.vista;

import com.mycompany.vlag.modelo.Cliente;
import com.mycompany.vlag.servicio.GestionComandas;
import com.mycompany.vlag.servicio.ReglaNegocioException;
import com.mycompany.vlag.vista.modelos.RendererClientes;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Diálogo enfocado EXCLUSIVAMENTE en MODIFICAR y BORRAR clientes existentes.
 * Permite corregir errores tipográficos de nombre o cédula, o eliminar clientes erróneos.
 * 
 * @author VLAG Team
 */
public class GestionClientesDialog extends JDialog {

    private static final Color COLOR_NAVY = new Color(27, 56, 134);
    private static final Color COLOR_FONDO_VENTANA = new Color(241, 245, 248);
    private static final Color COLOR_ROJO_ELIMINAR = new Color(211, 47, 47);
    private static final Color COLOR_AZUL_ACCION = new Color(44, 108, 217);

    private final GestionComandas gestionComandas;
    private final DefaultListModel<Cliente> modeloLista;
    private List<Cliente> listaTodosLosClientes;
    private Cliente clienteEnEdicion;

    // Componentes del Formulario de Modificación
    private JLabel lblClienteSeleccionado;
    private JTextField txtCedula;
    private JTextField txtNombre;
    private JButton btnGuardar;
    private JButton btnEliminar;
    private JButton btnCerrar;

    // Componentes del Directorio
    private JTextField txtBuscar;
    private JList<Cliente> lstClientes;
    private JLabel lblConteo;

    public GestionClientesDialog(Frame parent, boolean modal) {
        this(parent, modal, null, null);
    }

    public GestionClientesDialog(Frame parent, boolean modal, Cliente clienteInicial) {
        this(parent, modal, clienteInicial, null);
    }

    public GestionClientesDialog(Frame parent, boolean modal, Cliente clienteInicial, String cedulaSugerida) {
        super(parent, modal);
        this.gestionComandas = new GestionComandas();
        this.modeloLista = new DefaultListModel<>();
        this.listaTodosLosClientes = new ArrayList<>();

        construirInterfaz();
        cargarClientesDesdeBD();

        if (clienteInicial != null && clienteInicial.getIdCliente() > 0) {
            cargarClienteEnFormulario(clienteInicial);
            seleccionarClienteEnLista(clienteInicial);
        } else if (cedulaSugerida != null && !cedulaSugerida.trim().isEmpty()) {
            txtBuscar.setText(cedulaSugerida.trim());
            if (!modeloLista.isEmpty()) {
                Cliente primero = modeloLista.getElementAt(0);
                cargarClienteEnFormulario(primero);
                lstClientes.setSelectedIndex(0);
            }
        } else if (!modeloLista.isEmpty()) {
            // Seleccionar el primer cliente real
            Cliente primero = modeloLista.getElementAt(0);
            cargarClienteEnFormulario(primero);
            lstClientes.setSelectedIndex(0);
        }
    }

    public Cliente getClienteSeleccionado() {
        return clienteEnEdicion;
    }

    private void construirInterfaz() {
        setTitle("VLAG - Modificar o Borrar Cliente");
        setSize(840, 480);
        setMinimumSize(new Dimension(780, 420));
        setLocationRelativeTo(getParent());
        getContentPane().setBackground(COLOR_FONDO_VENTANA);
        setLayout(new BorderLayout());

        // 1. Cabecera Azul Corporativa
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(COLOR_NAVY);
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JPanel pnlTitulos = new JPanel(new BorderLayout(8, 0));
        pnlTitulos.setOpaque(false);
        JLabel lblLogo = new JLabel("VEGALIA");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 19));
        lblLogo.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("|   MODIFICAR O BORRAR CLIENTE");
        lblSub.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblSub.setForeground(new Color(168, 196, 240));

        pnlTitulos.add(lblLogo, BorderLayout.WEST);
        pnlTitulos.add(lblSub, BorderLayout.CENTER);

        JLabel lblInfo = new JLabel("✏️ Modifica errores en C.I. / Nombre o borra clientes creados por equivocación");
        lblInfo.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblInfo.setForeground(new Color(215, 230, 255));

        pnlHeader.add(pnlTitulos, BorderLayout.WEST);
        pnlHeader.add(lblInfo, BorderLayout.EAST);
        add(pnlHeader, BorderLayout.NORTH);

        // 2. Contenedor Principal (Panel Izquierdo Formulario + Panel Derecho Lista)
        JPanel pnlCuerpo = new JPanel(new GridBagLayout());
        pnlCuerpo.setBackground(COLOR_FONDO_VENTANA);
        pnlCuerpo.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 0, 10);
        gbc.weightx = 0.50;
        gbc.weighty = 1.0;
        gbc.gridx = 0;
        gbc.gridy = 0;
        pnlCuerpo.add(crearPanelFormulario(), gbc);

        gbc.insets = new Insets(0, 2, 0, 0);
        gbc.weightx = 0.50;
        gbc.gridx = 1;
        pnlCuerpo.add(crearPanelDirectorio(), gbc);

        add(pnlCuerpo, BorderLayout.CENTER);
    }

    private JPanel crearPanelFormulario() {
        JPanel pnl = new JPanel(new GridBagLayout());
        pnl.setBackground(Color.WHITE);
        pnl.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_NAVY, 1, true),
                " Corregir Datos del Cliente ",
                TitledBorder.LEADING,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                COLOR_NAVY
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 14, 8, 14);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 2;

        lblClienteSeleccionado = new JLabel("Seleccione un cliente para editar");
        lblClienteSeleccionado.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblClienteSeleccionado.setForeground(COLOR_NAVY);
        pnl.add(lblClienteSeleccionado, g);

        // Campo Cédula
        g.gridy++;
        g.gridwidth = 1;
        g.weightx = 0.35;
        JLabel lblCed = new JLabel("Cédula / C.I.: *");
        lblCed.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pnl.add(lblCed, g);

        g.gridx = 1;
        g.weightx = 0.65;
        txtCedula = new JTextField();
        txtCedula.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtCedula.setBorder(new LineBorder(COLOR_AZUL_ACCION, 1, true));
        txtCedula.setPreferredSize(new Dimension(180, 28));
        txtCedula.addActionListener(e -> txtNombre.requestFocus());
        pnl.add(txtCedula, g);

        // Campo Nombre
        g.gridx = 0;
        g.gridy++;
        g.weightx = 0.35;
        JLabel lblNom = new JLabel("Nombre y Apellido: *");
        lblNom.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pnl.add(lblNom, g);

        g.gridx = 1;
        g.weightx = 0.65;
        txtNombre = new JTextField();
        txtNombre.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtNombre.setBorder(new LineBorder(COLOR_AZUL_ACCION, 1, true));
        txtNombre.setPreferredSize(new Dimension(180, 28));
        txtNombre.addActionListener(e -> guardarModificacion());
        pnl.add(txtNombre, g);

        // Espaciador vertical
        g.gridx = 0;
        g.gridy++;
        g.gridwidth = 2;
        g.insets = new Insets(20, 14, 6, 14);

        // Botones de acción (Guardar Cambios, Borrar Cliente, Cerrar)
        JPanel pnlBotones = new JPanel(new GridBagLayout());
        pnlBotones.setOpaque(false);
        GridBagConstraints gbBtn = new GridBagConstraints();
        gbBtn.fill = GridBagConstraints.HORIZONTAL;
        gbBtn.insets = new Insets(5, 4, 5, 4);

        btnGuardar = new JButton("💾 Guardar Cambios");
        btnGuardar.setBackground(COLOR_NAVY);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnGuardar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGuardar.setPreferredSize(new Dimension(280, 36));
        btnGuardar.addActionListener(e -> guardarModificacion());

        btnEliminar = new JButton("🗑️ Borrar Cliente");
        btnEliminar.setBackground(COLOR_ROJO_ELIMINAR);
        btnEliminar.setForeground(Color.WHITE);
        btnEliminar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnEliminar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEliminar.setPreferredSize(new Dimension(280, 34));
        btnEliminar.addActionListener(e -> eliminarClienteSeleccionado());

        btnCerrar = new JButton("Cerrar");
        btnCerrar.setBackground(new Color(240, 244, 250));
        btnCerrar.setForeground(COLOR_NAVY);
        btnCerrar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnCerrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCerrar.setPreferredSize(new Dimension(280, 30));
        btnCerrar.addActionListener(e -> dispose());

        gbBtn.gridx = 0;
        gbBtn.gridy = 0;
        gbBtn.weightx = 1.0;
        pnlBotones.add(btnGuardar, gbBtn);

        gbBtn.gridy = 1;
        pnlBotones.add(btnEliminar, gbBtn);

        gbBtn.gridy = 2;
        pnlBotones.add(btnCerrar, gbBtn);

        pnl.add(pnlBotones, g);

        return pnl;
    }

    private JPanel crearPanelDirectorio() {
        JPanel pnl = new JPanel(new BorderLayout(0, 8));
        pnl.setBackground(Color.WHITE);
        pnl.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_NAVY, 1, true),
                " Seleccionar Cliente a Modificar o Borrar ",
                TitledBorder.LEADING,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                COLOR_NAVY
        ));

        // Barra de búsqueda rápida
        JPanel pnlBusqueda = new JPanel(new BorderLayout(6, 0));
        pnlBusqueda.setOpaque(false);
        pnlBusqueda.setBorder(BorderFactory.createEmptyBorder(6, 8, 4, 8));

        JLabel lblBuscar = new JLabel("🔍 Buscar:");
        lblBuscar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblBuscar.setForeground(COLOR_NAVY);

        txtBuscar = new JTextField();
        txtBuscar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtBuscar.setPreferredSize(new Dimension(180, 26));
        txtBuscar.setToolTipText("Escribe cédula o nombre para buscar");
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filtrarClientes(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filtrarClientes(); }
            @Override
            public void changedUpdate(DocumentEvent e) { filtrarClientes(); }
        });

        JButton btnLimpiarBuscar = new JButton("✕");
        btnLimpiarBuscar.setFont(new Font("Segoe UI", Font.BOLD, 10));
        btnLimpiarBuscar.setToolTipText("Limpiar búsqueda");
        btnLimpiarBuscar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLimpiarBuscar.addActionListener(e -> {
            txtBuscar.setText("");
            txtBuscar.requestFocus();
        });

        pnlBusqueda.add(lblBuscar, BorderLayout.WEST);
        pnlBusqueda.add(txtBuscar, BorderLayout.CENTER);
        pnlBusqueda.add(btnLimpiarBuscar, BorderLayout.EAST);
        pnl.add(pnlBusqueda, BorderLayout.NORTH);

        // Lista de Clientes
        lstClientes = new JList<>(modeloLista);
        lstClientes.setCellRenderer(new RendererClientes());
        lstClientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lstClientes.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Cliente sel = lstClientes.getSelectedValue();
                if (sel != null) {
                    cargarClienteEnFormulario(sel);
                }
            }
        });

        JScrollPane scroll = new JScrollPane(lstClientes);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        scroll.getViewport().setBackground(Color.WHITE);
        pnl.add(scroll, BorderLayout.CENTER);

        // Pie de conteo
        lblConteo = new JLabel(" Total: 0 clientes registrados");
        lblConteo.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblConteo.setForeground(new Color(120, 125, 135));
        lblConteo.setBorder(BorderFactory.createEmptyBorder(4, 10, 6, 8));
        pnl.add(lblConteo, BorderLayout.SOUTH);

        return pnl;
    }

    private void cargarClientesDesdeBD() {
        try {
            listaTodosLosClientes = gestionComandas.listarClientes();
            filtrarClientes();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar clientes: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filtrarClientes() {
        String texto = txtBuscar.getText() != null ? txtBuscar.getText().trim().toLowerCase() : "";
        modeloLista.clear();
        for (Cliente c : listaTodosLosClientes) {
            String nom = (c.getNombre() != null ? c.getNombre().toLowerCase() : "");
            String ape = (c.getApellido() != null ? c.getApellido().toLowerCase() : "");
            String ci = (c.getCedula() != null ? c.getCedula().toLowerCase() : "");
            if (texto.isEmpty() || nom.contains(texto) || ape.contains(texto) || ci.contains(texto)) {
                modeloLista.addElement(c);
            }
        }
        lblConteo.setText(" Clientes: " + modeloLista.size() + " de " + listaTodosLosClientes.size());
    }

    private void cargarClienteEnFormulario(Cliente c) {
        if (c == null) return;
        this.clienteEnEdicion = c;

        String nombreCompleto = c.getNombre() != null ? c.getNombre() : "";
        if (c.getApellido() != null && !c.getApellido().trim().isEmpty()) {
            nombreCompleto += " " + c.getApellido().trim();
        }

        lblClienteSeleccionado.setText("Cliente #" + c.getIdCliente() + ": " + nombreCompleto);

        boolean esClienteRapido = "0".equals(c.getCedula()) || 
                (c.getNombre() != null && (c.getNombre().toLowerCase().contains("consumidor") || c.getNombre().toLowerCase().contains("cliente r")));
        btnEliminar.setEnabled(!esClienteRapido);
        btnGuardar.setEnabled(!esClienteRapido);

        txtCedula.setText(c.getCedula() != null ? c.getCedula() : "");
        txtNombre.setText(nombreCompleto.trim());

        if (esClienteRapido) {
            lblClienteSeleccionado.setText("Cliente Rápido (Cliente protegido)");
        }
    }

    private void seleccionarClienteEnLista(Cliente target) {
        if (target == null) return;
        for (int i = 0; i < modeloLista.size(); i++) {
            Cliente item = modeloLista.getElementAt(i);
            if (item.getIdCliente() == target.getIdCliente()) {
                lstClientes.setSelectedIndex(i);
                lstClientes.ensureIndexIsVisible(i);
                break;
            }
        }
    }

    private void guardarModificacion() {
        if (clienteEnEdicion == null || clienteEnEdicion.getIdCliente() <= 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente de la lista para modificar.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean esClienteRapido = "0".equals(clienteEnEdicion.getCedula()) || 
                (clienteEnEdicion.getNombre() != null && (clienteEnEdicion.getNombre().toLowerCase().contains("consumidor") || clienteEnEdicion.getNombre().toLowerCase().contains("cliente r")));
        if (esClienteRapido) {
            JOptionPane.showMessageDialog(this, "No se puede modificar el 'Cliente Rápido'.", "Protegido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String cedula = txtCedula.getText().trim();
        String nombreCompleto = txtNombre.getText().trim();

        if (cedula.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debe ingresar la cédula o C.I. del cliente.", "Campo Obligatorio", JOptionPane.WARNING_MESSAGE);
            txtCedula.requestFocus();
            return;
        }

        if (nombreCompleto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debe ingresar el nombre del cliente.", "Campo Obligatorio", JOptionPane.WARNING_MESSAGE);
            txtNombre.requestFocus();
            return;
        }

        String nombre = nombreCompleto;
        String apellido = "";
        int espacioIdx = nombreCompleto.indexOf(" ");
        if (espacioIdx > 0) {
            nombre = nombreCompleto.substring(0, espacioIdx).trim();
            apellido = nombreCompleto.substring(espacioIdx + 1).trim();
        }

        if (nombre.length() > 15) nombre = nombre.substring(0, 15);
        if (apellido.length() > 15) apellido = apellido.substring(0, 15);

        clienteEnEdicion.setCedula(cedula);
        clienteEnEdicion.setNombre(nombre);
        clienteEnEdicion.setApellido(apellido);

        try {
            gestionComandas.guardarCliente(clienteEnEdicion);
            JOptionPane.showMessageDialog(this, "Cliente modificado exitosamente: " + nombreCompleto + " (C.I. " + cedula + ")", "Modificación Exitosa", JOptionPane.INFORMATION_MESSAGE);

            cargarClientesDesdeBD();
            seleccionarClienteEnLista(clienteEnEdicion);
            cargarClienteEnFormulario(clienteEnEdicion);

        } catch (ReglaNegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atención", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar en base de datos: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarClienteSeleccionado() {
        if (clienteEnEdicion == null || clienteEnEdicion.getIdCliente() <= 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente de la lista para borrar.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean esClienteRapido = "0".equals(clienteEnEdicion.getCedula()) || 
                (clienteEnEdicion.getNombre() != null && (clienteEnEdicion.getNombre().toLowerCase().contains("consumidor") || clienteEnEdicion.getNombre().toLowerCase().contains("cliente r")));
        if (esClienteRapido) {
            JOptionPane.showMessageDialog(this, "No se puede borrar el 'Cliente Rápido'.", "Protegido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int resp = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de BORRAR al cliente:\n" +
                clienteEnEdicion.getNombre() + " " + clienteEnEdicion.getApellido() + " (C.I. " + clienteEnEdicion.getCedula() + ")?\n" +
                "Esta acción es permanente.",
                "Confirmar Eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (resp == JOptionPane.YES_OPTION) {
            try {
                gestionComandas.eliminarCliente(clienteEnEdicion.getIdCliente());
                JOptionPane.showMessageDialog(this, "Cliente borrado correctamente.", "Eliminado", JOptionPane.INFORMATION_MESSAGE);

                this.clienteEnEdicion = null;
                txtCedula.setText("");
                txtNombre.setText("");
                lblClienteSeleccionado.setText("Seleccione un cliente para editar");
                cargarClientesDesdeBD();

            } catch (ReglaNegocioException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Eliminación Denegada", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error al borrar en base de datos: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
