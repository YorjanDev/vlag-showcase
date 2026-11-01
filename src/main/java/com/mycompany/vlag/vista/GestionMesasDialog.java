/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.vista;

import com.mycompany.vlag.modelo.Mesa;
import com.mycompany.vlag.servicio.GestionComandas;
import com.mycompany.vlag.servicio.ReglaNegocioException;
import com.mycompany.vlag.vista.modelos.RendererMesas;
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
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Ventana modal para la Gestión de Mesas del restaurante Vegalia.
 * Permite agregar mesas, modificar capacidades libremente (sin límites rígidos),
 * quitar mesas y unir mesas dinámicamente sumando capacidades.
 * 
 * @author VLAG Team
 */
public class GestionMesasDialog extends JDialog {

    private static final Color COLOR_NAVY = new Color(27, 56, 134);
    private static final Color COLOR_FONDO_VENTANA = new Color(241, 245, 248);
    private static final Color COLOR_ROJO_ELIMINAR = new Color(211, 47, 47);
    private static final Color COLOR_AZUL_ACCION = new Color(44, 108, 217);
    private static final Color COLOR_VERDE_UNIR = new Color(34, 139, 34);

    private final GestionComandas gestionComandas;
    private final DefaultListModel<Mesa> modeloLista;
    private List<Mesa> listaTodasLasMesas;
    private Mesa mesaEnEdicion;

    // Componentes del Formulario de Mesa
    private JLabel lblMesaSeleccionada;
    private JSpinner spnNumeroMesa;
    private JSpinner spnCapacidad;
    private JLabel lblCapacidadCalculada;
    private JButton btnNuevaMesa;
    private JButton btnGuardarMesa;
    private JButton btnEliminarMesa;

    // Componentes de Unión de Mesas
    private JComboBox<Mesa> cmbMesasParaUnir;
    private JButton btnUnirMesas;
    private JButton btnDesunirMesas;

    // Componentes del Directorio
    private JTextField txtBuscar;
    private JList<Mesa> lstMesas;
    private JLabel lblConteo;

    public GestionMesasDialog(Frame parent, boolean modal) {
        super(parent, modal);
        this.gestionComandas = new GestionComandas();
        this.modeloLista = new DefaultListModel<>();
        this.listaTodasLasMesas = new ArrayList<>();

        construirInterfaz();
        cargarMesasDesdeBD();

        if (!modeloLista.isEmpty()) {
            seleccionarMesaEnLista(modeloLista.getElementAt(0));
        }
    }

    private void construirInterfaz() {
        setTitle("VLAG - Gestión y Unión de Mesas");
        setSize(920, 600);
        setMinimumSize(new Dimension(850, 520));
        setLocationRelativeTo(getParent());
        getContentPane().setBackground(COLOR_FONDO_VENTANA);
        setLayout(new BorderLayout());

        // 1. Cabecera Corporativa Vegalia
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(COLOR_NAVY);
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JPanel pnlTitulos = new JPanel(new BorderLayout(8, 0));
        pnlTitulos.setOpaque(false);
        JLabel lblLogo = new JLabel("VEGALIA");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 19));
        lblLogo.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("|   GESTIÓN Y UNIÓN DE MESAS");
        lblSub.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblSub.setForeground(new Color(168, 196, 240));

        pnlTitulos.add(lblLogo, BorderLayout.WEST);
        pnlTitulos.add(lblSub, BorderLayout.CENTER);

        JLabel lblInfo = new JLabel("🪑 Configura puestos libres, agrega/quita mesas y únelas para grupos grandes");
        lblInfo.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblInfo.setForeground(new Color(215, 230, 255));

        pnlHeader.add(pnlTitulos, BorderLayout.WEST);
        pnlHeader.add(lblInfo, BorderLayout.EAST);
        add(pnlHeader, BorderLayout.NORTH);

        // 2. Contenedor Principal (Panel Izquierdo Edición/Unión + Panel Derecho Salón)
        JPanel pnlCuerpo = new JPanel(new GridBagLayout());
        pnlCuerpo.setBackground(COLOR_FONDO_VENTANA);
        pnlCuerpo.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 0, 10);
        gbc.weightx = 0.52;
        gbc.weighty = 1.0;
        gbc.gridx = 0;
        gbc.gridy = 0;
        pnlCuerpo.add(crearPanelOperaciones(), gbc);

        gbc.insets = new Insets(0, 2, 0, 0);
        gbc.weightx = 0.48;
        gbc.gridx = 1;
        pnlCuerpo.add(crearPanelDirectorio(), gbc);

        add(pnlCuerpo, BorderLayout.CENTER);
    }

    private JPanel crearPanelOperaciones() {
        JPanel pnlContenedor = new JPanel(new BorderLayout(0, 10));
        pnlContenedor.setOpaque(false);

        // Subpanel 1: Modificar / Crear Mesa
        JPanel pnlMesa = new JPanel(new GridBagLayout());
        pnlMesa.setBackground(Color.WHITE);
        pnlMesa.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_NAVY, 1, true),
                " Datos de la Mesa (Puestos Libres) ",
                TitledBorder.LEADING,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                COLOR_NAVY
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 12, 6, 12);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 2;

        lblMesaSeleccionada = new JLabel("Mesa en edición");
        lblMesaSeleccionada.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblMesaSeleccionada.setForeground(COLOR_NAVY);
        pnlMesa.add(lblMesaSeleccionada, g);

        // Campo Número de Mesa
        g.gridy++;
        g.gridwidth = 1;
        g.weightx = 0.40;
        JLabel lblNum = new JLabel("Número de Mesa: *");
        lblNum.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pnlMesa.add(lblNum, g);

        g.gridx = 1;
        g.weightx = 0.60;
        spnNumeroMesa = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        spnNumeroMesa.setFont(new Font("Segoe UI", Font.BOLD, 13));
        spnNumeroMesa.setPreferredSize(new Dimension(140, 28));
        pnlMesa.add(spnNumeroMesa, g);

        // Campo Capacidad (Puestos libres personalizables)
        g.gridx = 0;
        g.gridy++;
        g.weightx = 0.40;
        JLabel lblCap = new JLabel("Puestos / Capacidad: *");
        lblCap.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pnlMesa.add(lblCap, g);

        g.gridx = 1;
        g.weightx = 0.60;
        spnCapacidad = new JSpinner(new SpinnerNumberModel(4, 1, 100, 1));
        spnCapacidad.setFont(new Font("Segoe UI", Font.BOLD, 13));
        spnCapacidad.setPreferredSize(new Dimension(140, 28));
        spnCapacidad.addChangeListener(e -> actualizarTextoCapacidadCalculada());
        pnlMesa.add(spnCapacidad, g);

        // Indicador de Puestos Totales
        g.gridx = 0;
        g.gridy++;
        g.gridwidth = 2;
        lblCapacidadCalculada = new JLabel("Capacidad base: 4 personas");
        lblCapacidadCalculada.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblCapacidadCalculada.setForeground(new Color(90, 100, 115));
        pnlMesa.add(lblCapacidadCalculada, g);

        // Botones de Mesa: Guardar, Nueva, Quitar
        g.gridy++;
        JPanel pnlBotonesMesa = new JPanel(new GridBagLayout());
        pnlBotonesMesa.setOpaque(false);
        GridBagConstraints gbB = new GridBagConstraints();
        gbB.insets = new Insets(4, 4, 4, 4);
        gbB.fill = GridBagConstraints.HORIZONTAL;
        gbB.weightx = 0.33;

        btnNuevaMesa = new JButton("➕ Nueva Mesa");
        btnNuevaMesa.setBackground(new Color(230, 240, 255));
        btnNuevaMesa.setForeground(COLOR_NAVY);
        btnNuevaMesa.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnNuevaMesa.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnNuevaMesa.addActionListener(e -> prepararNuevaMesa());
        pnlBotonesMesa.add(btnNuevaMesa, gbB);

        btnGuardarMesa = new JButton("💾 Guardar Mesa");
        btnGuardarMesa.setBackground(COLOR_NAVY);
        btnGuardarMesa.setForeground(Color.WHITE);
        btnGuardarMesa.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnGuardarMesa.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGuardarMesa.addActionListener(e -> guardarMesa());
        gbB.gridx = 1;
        pnlBotonesMesa.add(btnGuardarMesa, gbB);

        btnEliminarMesa = new JButton("🗑️ Quitar Mesa");
        btnEliminarMesa.setBackground(COLOR_ROJO_ELIMINAR);
        btnEliminarMesa.setForeground(Color.WHITE);
        btnEliminarMesa.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnEliminarMesa.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEliminarMesa.addActionListener(e -> eliminarMesa());
        gbB.gridx = 2;
        pnlBotonesMesa.add(btnEliminarMesa, gbB);

        pnlMesa.add(pnlBotonesMesa, g);
        pnlContenedor.add(pnlMesa, BorderLayout.NORTH);

        // Subpanel 2: Unión Dinámica de Mesas
        JPanel pnlUnion = new JPanel(new GridBagLayout());
        pnlUnion.setBackground(Color.WHITE);
        pnlUnion.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_NAVY, 1, true),
                " 🔗 Unir / Separar Mesas (Combinar Puestos) ",
                TitledBorder.LEADING,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                COLOR_NAVY
        ));

        GridBagConstraints gu = new GridBagConstraints();
        gu.insets = new Insets(6, 12, 6, 12);
        gu.fill = GridBagConstraints.HORIZONTAL;
        gu.gridx = 0;
        gu.gridy = 0;
        gu.gridwidth = 2;

        JLabel lblExplicacion = new JLabel("<html>Une mesas libres para sumar su capacidad en una sola mesa (ej: Mesa 1 con 4 puestos + Mesa 2 con 4 puestos = <b>8 puestos disponibles</b>).</html>");
        lblExplicacion.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblExplicacion.setForeground(new Color(60, 70, 85));
        pnlUnion.add(lblExplicacion, gu);

        gu.gridy++;
        gu.gridwidth = 1;
        gu.weightx = 0.35;
        JLabel lblCombo = new JLabel("Unir con otra mesa:");
        lblCombo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlUnion.add(lblCombo, gu);

        gu.gridx = 1;
        gu.weightx = 0.65;
        cmbMesasParaUnir = new JComboBox<>();
        cmbMesasParaUnir.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbMesasParaUnir.setPreferredSize(new Dimension(180, 28));
        pnlUnion.add(cmbMesasParaUnir, gu);

        gu.gridx = 0;
        gu.gridy++;
        gu.gridwidth = 2;
        JPanel pnlBotonesUnion = new JPanel(new GridBagLayout());
        pnlBotonesUnion.setOpaque(false);
        GridBagConstraints gbu = new GridBagConstraints();
        gbu.insets = new Insets(6, 4, 4, 4);
        gbu.fill = GridBagConstraints.HORIZONTAL;
        gbu.weightx = 0.5;

        btnUnirMesas = new JButton("🔗 Unir Mesas");
        btnUnirMesas.setBackground(COLOR_VERDE_UNIR);
        btnUnirMesas.setForeground(Color.WHITE);
        btnUnirMesas.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnUnirMesas.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnUnirMesas.setPreferredSize(new Dimension(150, 32));
        btnUnirMesas.addActionListener(e -> ejecutarUnionDeMesas());
        pnlBotonesUnion.add(btnUnirMesas, gbu);

        btnDesunirMesas = new JButton("🔓 Separar / Desunir");
        btnDesunirMesas.setBackground(new Color(240, 244, 250));
        btnDesunirMesas.setForeground(COLOR_NAVY);
        btnDesunirMesas.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnDesunirMesas.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDesunirMesas.setPreferredSize(new Dimension(150, 32));
        btnDesunirMesas.addActionListener(e -> ejecutarDesunionDeMesas());
        gbu.gridx = 1;
        pnlBotonesUnion.add(btnDesunirMesas, gbu);

        pnlUnion.add(pnlBotonesUnion, gu);
        pnlContenedor.add(pnlUnion, BorderLayout.CENTER);

        // Botón Cerrar al pie
        JButton btnCerrar = new JButton("Cerrar Ventana");
        btnCerrar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnCerrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCerrar.setPreferredSize(new Dimension(120, 30));
        btnCerrar.addActionListener(e -> dispose());
        pnlContenedor.add(btnCerrar, BorderLayout.SOUTH);

        return pnlContenedor;
    }

    private JPanel crearPanelDirectorio() {
        JPanel pnl = new JPanel(new BorderLayout(0, 8));
        pnl.setBackground(Color.WHITE);
        pnl.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_NAVY, 1, true),
                " Salón de Mesas del Restaurante ",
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
        txtBuscar.setToolTipText("Escribe número de mesa o capacidad");
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filtrarMesas(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filtrarMesas(); }
            @Override
            public void changedUpdate(DocumentEvent e) { filtrarMesas(); }
        });

        pnlBusqueda.add(lblBuscar, BorderLayout.WEST);
        pnlBusqueda.add(txtBuscar, BorderLayout.CENTER);
        pnl.add(pnlBusqueda, BorderLayout.NORTH);

        // Lista de Mesas con Renderer personalizado
        lstMesas = new JList<>(modeloLista);
        lstMesas.setCellRenderer(new RendererMesas());
        lstMesas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lstMesas.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Mesa sel = lstMesas.getSelectedValue();
                if (sel != null) {
                    cargarMesaEnFormulario(sel);
                }
            }
        });

        JScrollPane scroll = new JScrollPane(lstMesas);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        scroll.getViewport().setBackground(Color.WHITE);
        pnl.add(scroll, BorderLayout.CENTER);

        // Pie de conteo
        lblConteo = new JLabel(" Total: 0 mesas configuradas");
        lblConteo.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblConteo.setForeground(new Color(110, 120, 135));
        lblConteo.setBorder(BorderFactory.createEmptyBorder(4, 10, 6, 8));
        pnl.add(lblConteo, BorderLayout.SOUTH);

        return pnl;
    }

    private void cargarMesasDesdeBD() {
        try {
            listaTodasLasMesas = gestionComandas.listarTodasLasMesas();
            filtrarMesas();
            actualizarComboMesasParaUnir();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar mesas: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filtrarMesas() {
        String texto = txtBuscar.getText() != null ? txtBuscar.getText().trim().toLowerCase() : "";
        modeloLista.clear();
        for (Mesa m : listaTodasLasMesas) {
            String numStr = String.valueOf(m.getNumeroMesa());
            String capStr = String.valueOf(m.getCapacidadTotal());
            String estStr = m.getEstado() != null ? m.getEstado().toLowerCase() : "";
            if (texto.isEmpty() || numStr.contains(texto) || capStr.contains(texto) || estStr.contains(texto)) {
                modeloLista.addElement(m);
            }
        }
        lblConteo.setText(" Mesas en salón: " + modeloLista.size() + " de " + listaTodasLasMesas.size());
    }

    private void cargarMesaEnFormulario(Mesa m) {
        if (m == null) return;
        this.mesaEnEdicion = m;

        lblMesaSeleccionada.setText("Mesa #" + m.getNumeroMesa() + " — " + m.getEstado());
        spnNumeroMesa.setValue(m.getNumeroMesa());
        spnCapacidad.setValue(m.getCapacidad());

        boolean estaOcupada = "Ocupada".equalsIgnoreCase(m.getEstado());
        btnEliminarMesa.setEnabled(!estaOcupada);
        btnUnirMesas.setEnabled(!estaOcupada && !m.estaUnidaAotra());
        btnDesunirMesas.setEnabled(m.tieneMesasUnidas() || m.estaUnidaAotra());

        actualizarTextoCapacidadCalculada();
        actualizarComboMesasParaUnir();
    }

    private void actualizarTextoCapacidadCalculada() {
        int capBase = (Integer) spnCapacidad.getValue();
        if (mesaEnEdicion != null && mesaEnEdicion.tieneMesasUnidas()) {
            int extra = 0;
            for (Mesa h : mesaEnEdicion.getMesasUnidas()) {
                extra += h.getCapacidad();
            }
            lblCapacidadCalculada.setText("<html>Capacidad base: " + capBase + " + uniones (" + extra + ") = <b>" + (capBase + extra) + " puestos totales</b></html>");
        } else if (mesaEnEdicion != null && mesaEnEdicion.estaUnidaAotra()) {
            lblCapacidadCalculada.setText("Mesa secundaria unida a Mesa #" + mesaEnEdicion.getIdMesaPadre() + " (" + capBase + " puestos aportados)");
        } else {
            lblCapacidadCalculada.setText("Capacidad libre: " + capBase + " puestos disponibles");
        }
    }

    private void prepararNuevaMesa() {
        this.mesaEnEdicion = null;
        int proximoNumero = 1;
        for (Mesa m : listaTodasLasMesas) {
            if (m.getNumeroMesa() >= proximoNumero) {
                proximoNumero = m.getNumeroMesa() + 1;
            }
        }
        lblMesaSeleccionada.setText("Crear Nueva Mesa #" + proximoNumero);
        spnNumeroMesa.setValue(proximoNumero);
        spnCapacidad.setValue(4);
        lblCapacidadCalculada.setText("Capacidad libre: 4 puestos");
        btnEliminarMesa.setEnabled(false);
        btnUnirMesas.setEnabled(false);
        btnDesunirMesas.setEnabled(false);
        lstMesas.clearSelection();
    }

    private void guardarMesa() {
        int numero = (Integer) spnNumeroMesa.getValue();
        int capacidad = (Integer) spnCapacidad.getValue();

        if (numero <= 0) {
            JOptionPane.showMessageDialog(this, "El número de mesa debe ser mayor a 0.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (capacidad <= 0) {
            JOptionPane.showMessageDialog(this, "La capacidad debe ser de al menos 1 puesto.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (mesaEnEdicion == null || mesaEnEdicion.getIdMesa() == 0) {
                Mesa nueva = new Mesa();
                nueva.setNumeroMesa(numero);
                nueva.setCapacidad(capacidad);
                nueva.setEstado("Libre");
                gestionComandas.guardarMesa(nueva);
                JOptionPane.showMessageDialog(this, "Mesa #" + numero + " con " + capacidad + " puestos creada exitosamente.", "Mesa Creada", JOptionPane.INFORMATION_MESSAGE);
                cargarMesasDesdeBD();
                seleccionarMesaPorId(nueva.getIdMesa());
            } else {
                mesaEnEdicion.setNumeroMesa(numero);
                mesaEnEdicion.setCapacidad(capacidad);
                gestionComandas.guardarMesa(mesaEnEdicion);
                JOptionPane.showMessageDialog(this, "Mesa #" + numero + " modificada exitosamente con " + capacidad + " puestos.", "Mesa Modificada", JOptionPane.INFORMATION_MESSAGE);
                int idGuardado = mesaEnEdicion.getIdMesa();
                cargarMesasDesdeBD();
                seleccionarMesaPorId(idGuardado);
            }
        } catch (ReglaNegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error en base de datos: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarMesa() {
        if (mesaEnEdicion == null || mesaEnEdicion.getIdMesa() <= 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una mesa para quitar.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int resp = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de quitar del restaurante la Mesa #" + mesaEnEdicion.getNumeroMesa() +
                " (" + mesaEnEdicion.getCapacidad() + " puestos)?",
                "Confirmar Eliminación de Mesa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (resp == JOptionPane.YES_OPTION) {
            try {
                gestionComandas.eliminarMesa(mesaEnEdicion.getIdMesa());
                JOptionPane.showMessageDialog(this, "Mesa quitada correctamente.", "Mesa Eliminada", JOptionPane.INFORMATION_MESSAGE);
                prepararNuevaMesa();
                cargarMesasDesdeBD();
            } catch (ReglaNegocioException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Atención", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error al quitar la mesa: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void actualizarComboMesasParaUnir() {
        DefaultComboBoxModel<Mesa> comboModel = new DefaultComboBoxModel<>();
        for (Mesa m : listaTodasLasMesas) {
            // Solo mesas en estado Libre, que no sean hijas de otra, y diferentes a la que se está editando
            if (mesaEnEdicion != null && m.getIdMesa() == mesaEnEdicion.getIdMesa()) {
                continue;
            }
            if ("Libre".equalsIgnoreCase(m.getEstado()) && !m.estaUnidaAotra()) {
                comboModel.addElement(m);
            }
        }
        cmbMesasParaUnir.setModel(comboModel);
        btnUnirMesas.setEnabled(comboModel.getSize() > 0 && mesaEnEdicion != null && !mesaEnEdicion.estaUnidaAotra() && !"Ocupada".equalsIgnoreCase(mesaEnEdicion.getEstado()));
    }

    private void ejecutarUnionDeMesas() {
        if (mesaEnEdicion == null || mesaEnEdicion.getIdMesa() <= 0) {
            JOptionPane.showMessageDialog(this, "Seleccione la mesa principal que recibirá la unión.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Mesa secundaria = (Mesa) cmbMesasParaUnir.getSelectedItem();
        if (secundaria == null) {
            JOptionPane.showMessageDialog(this, "Seleccione otra mesa libre para unir.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int totalPuestos = mesaEnEdicion.getCapacidadTotal() + secundaria.getCapacidad();

        int resp = JOptionPane.showConfirmDialog(this,
                "¿Desea unir la Mesa #" + mesaEnEdicion.getNumeroMesa() + " (" + mesaEnEdicion.getCapacidad() + " puestos) con la " +
                "Mesa #" + secundaria.getNumeroMesa() + " (" + secundaria.getCapacidad() + " puestos)?\n\n" +
                "➜ Capacidad unida resultante: " + totalPuestos + " puestos disponibles.",
                "Confirmar Unión de Mesas",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (resp == JOptionPane.YES_OPTION) {
            try {
                gestionComandas.unirMesas(mesaEnEdicion.getIdMesa(), secundaria.getIdMesa());
                JOptionPane.showMessageDialog(this,
                        "¡Mesas unidas exitosamente!\n" +
                        "La Mesa #" + mesaEnEdicion.getNumeroMesa() + " ahora cuenta con " + totalPuestos + " puestos disponibles.",
                        "Unión Exitosa", JOptionPane.INFORMATION_MESSAGE);

                int idPrincipal = mesaEnEdicion.getIdMesa();
                cargarMesasDesdeBD();
                seleccionarMesaPorId(idPrincipal);

            } catch (ReglaNegocioException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Atención", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error al unir mesas: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void ejecutarDesunionDeMesas() {
        if (mesaEnEdicion == null || mesaEnEdicion.getIdMesa() <= 0) {
            return;
        }

        int resp = JOptionPane.showConfirmDialog(this,
                "¿Desea separar / desunir la Mesa #" + mesaEnEdicion.getNumeroMesa() +
                "?\nCada mesa volverá a su estado independiente con sus puestos originales.",
                "Confirmar Separación de Mesas",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (resp == JOptionPane.YES_OPTION) {
            try {
                if (mesaEnEdicion.estaUnidaAotra()) {
                    gestionComandas.desunirMesa(mesaEnEdicion.getIdMesa());
                } else {
                    gestionComandas.desunirTodasLasMesas(mesaEnEdicion.getIdMesa());
                }
                JOptionPane.showMessageDialog(this, "Las mesas se han separado correctamente.", "Mesas Separadas", JOptionPane.INFORMATION_MESSAGE);

                int idActual = mesaEnEdicion.getIdMesa();
                cargarMesasDesdeBD();
                seleccionarMesaPorId(idActual);

            } catch (ReglaNegocioException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Atención", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error al separar mesas: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void seleccionarMesaPorId(int idMesa) {
        for (int i = 0; i < modeloLista.size(); i++) {
            Mesa m = modeloLista.getElementAt(i);
            if (m.getIdMesa() == idMesa) {
                lstMesas.setSelectedIndex(i);
                lstMesas.ensureIndexIsVisible(i);
                cargarMesaEnFormulario(m);
                break;
            }
        }
    }

    private void seleccionarMesaEnLista(Mesa m) {
        seleccionarMesaPorId(m.getIdMesa());
    }
}
