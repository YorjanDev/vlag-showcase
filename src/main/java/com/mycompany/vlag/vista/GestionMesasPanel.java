/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.vlag.vista;

import com.mycompany.vlag.modelo.Mesa;
import com.mycompany.vlag.servicio.GestionComandas;
import com.mycompany.vlag.servicio.ReglaNegocioException;
import com.mycompany.vlag.vista.modelos.MesaTableModel;
import java.awt.Frame;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;

/**
 * Panel visual para la Gestión de Mesas del restaurante Vegalia.
 * Compatible al 100% con el diseñador visual (Matisse GUI Builder) de Apache NetBeans.
 * Permite agregar mesas, modificar capacidades sin límites rígidos, eliminar mesas
 * y unir mesas dinámicamente para sumar sus puestos en las comandas.
 * 
 * @author VLAG Team
 */
public class GestionMesasPanel extends javax.swing.JPanel {

    private final GestionComandas gestionComandas;
    private final MesaTableModel mesaTableModel;
    private List<Mesa> listaTodasLasMesas;
    private Mesa mesaSeleccionada;
    private Runnable callbackAlCambiar;

    /**
     * Constructor por defecto requerido por el diseñador visual de NetBeans.
     */
    public GestionMesasPanel() {
        this(null);
    }

    /**
     * Constructor con callback para notificar al panel de comandas cuando se realicen cambios.
     * 
     * @param onCambio Callback que se ejecuta cuando se crea, modifica, elimina o une una mesa.
     */
    public GestionMesasPanel(Runnable onCambio) {
        this.gestionComandas = new GestionComandas();
        this.mesaTableModel = new MesaTableModel();
        this.listaTodasLasMesas = new ArrayList<>();
        this.callbackAlCambiar = onCambio;

        initComponents();
        inicializarComponentesAdicionales();
        cargarMesasDesdeBD();
    }

    private void inicializarComponentesAdicionales() {
        tblMesas.setModel(mesaTableModel);
        tblMesas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblMesas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int fila = tblMesas.getSelectedRow();
                if (fila >= 0) {
                    seleccionarMesa(mesaTableModel.getMesaAt(fila));
                }
            }
        });
    }

    public void setCallbackAlCambiar(Runnable onCambio) {
        this.callbackAlCambiar = onCambio;
    }

    /**
     * Carga las mesas desde la base de datos y actualiza la tabla y combos.
     */
    public void cargarMesasDesdeBD() {
        try {
            listaTodasLasMesas = gestionComandas.listarTodasLasMesas();
            filtrarMesas(txtBuscar.getText());
            lblConteo.setText("Total mesas registradas: " + listaTodasLasMesas.size());

            if (!listaTodasLasMesas.isEmpty() && mesaSeleccionada == null) {
                seleccionarMesa(listaTodasLasMesas.get(0));
            } else if (mesaSeleccionada != null) {
                // Re-seleccionar para actualizar estado
                int idBuscado = mesaSeleccionada.getIdMesa();
                Mesa encontrada = listaTodasLasMesas.stream()
                        .filter(m -> m.getIdMesa() == idBuscado)
                        .findFirst()
                        .orElse(listaTodasLasMesas.isEmpty() ? null : listaTodasLasMesas.get(0));
                seleccionarMesa(encontrada);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar las mesas desde la base de datos:\n" + ex.getMessage(),
                    "Error de Conexión",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filtrarMesas(String filtro) {
        if (filtro == null || filtro.trim().isEmpty()) {
            mesaTableModel.setMesas(listaTodasLasMesas);
            return;
        }
        String f = filtro.trim().toLowerCase();
        List<Mesa> filtradas = new ArrayList<>();
        for (Mesa m : listaTodasLasMesas) {
            boolean coincideId = String.valueOf(m.getIdMesa()).contains(f);
            boolean coincideEstado = m.getEstado() != null && m.getEstado().toLowerCase().contains(f);
            boolean coincideCapacidad = String.valueOf(m.getCapacidad()).contains(f);
            boolean coincideTotal = String.valueOf(m.getCapacidadTotal()).contains(f);
            if (coincideId || coincideEstado || coincideCapacidad || coincideTotal) {
                filtradas.add(m);
            }
        }
        mesaTableModel.setMesas(filtradas);
    }

    private void seleccionarMesa(Mesa mesa) {
        this.mesaSeleccionada = mesa;
        if (mesa == null) {
            lblMesaPrincipalValor.setText("(Ninguna)");
            btnGuardar.setText("💾 Guardar");
            btnEliminar.setEnabled(false);
            btnUnir.setEnabled(false);
            btnDesunir.setEnabled(false);
            actualizarComboMesasDisponibles(null);
            return;
        }

        spnNumero.setValue(mesa.getIdMesa());
        spnCapacidad.setValue(mesa.getCapacidad());
        cmbEstado.setSelectedItem(mesa.getEstado());

        btnGuardar.setText("💾 Modificar Mesa " + mesa.getIdMesa());
        btnEliminar.setEnabled(true);

        // Actualizar sección de unión
        String infoMesa = "Mesa " + mesa.getIdMesa() + " (" + mesa.getCapacidad() + " puestos base)";
        if (mesa.getIdMesaPadre() != null) {
            infoMesa += " [Subordinada a Mesa " + mesa.getIdMesaPadre() + "]";
        } else if (mesa.getMesasUnidas() != null && !mesa.getMesasUnidas().isEmpty()) {
            infoMesa += " [" + mesa.getMesasUnidas().size() + " unida(s) = " + mesa.getCapacidadTotal() + " puestos]";
        }
        lblMesaPrincipalValor.setText(infoMesa);

        actualizarComboMesasDisponibles(mesa);

        boolean puedeUnir = (mesa.getIdMesaPadre() == null);
        boolean puedeDesunir = (mesa.getIdMesaPadre() != null) || (mesa.getMesasUnidas() != null && !mesa.getMesasUnidas().isEmpty());

        btnUnir.setEnabled(puedeUnir && cmbMesasDisponibles.getItemCount() > 0);
        btnDesunir.setEnabled(puedeDesunir);

        if (mesa.getIdMesaPadre() != null) {
            lblResultadoUnion.setText("Esta mesa está subordinada a la Mesa " + mesa.getIdMesaPadre() + ". Pulsa Desunir para liberarla.");
        } else if (mesa.getMesasUnidas() != null && !mesa.getMesasUnidas().isEmpty()) {
            lblResultadoUnion.setText("Mesa unida activa con " + mesa.getCapacidadTotal() + " puestos en comandas.");
        } else {
            lblResultadoUnion.setText("Mesa individual independiente.");
        }
    }

    private void actualizarComboMesasDisponibles(Mesa mesaActual) {
        DefaultComboBoxModel<Mesa> comboModel = new DefaultComboBoxModel<>();
        if (mesaActual != null && listaTodasLasMesas != null) {
            for (Mesa m : listaTodasLasMesas) {
                // Solo mesas que no sean la actual, no sean subordinadas a otra, y no sean hijas de la actual
                if (m.getIdMesa() != mesaActual.getIdMesa() && m.getIdMesaPadre() == null) {
                    comboModel.addElement(m);
                }
            }
        }
        cmbMesasDisponibles.setModel(comboModel);
    }

    private void notificarCambios() {
        if (callbackAlCambiar != null) {
            try {
                callbackAlCambiar.run();
            } catch (Exception ex) {
                System.err.println("Error en callbackAlCambiar: " + ex.getMessage());
            }
        }
    }

    /**
     * Muestra este panel dentro de un JDialog modal estándar.
     */
    public static void mostrarEnDialogo(java.awt.Component padre, Runnable onCambio) {
        Frame owner = JOptionPane.getFrameForComponent(padre);
        JDialog dialog = new JDialog(owner, "VLAG - Gestión y Unión de Mesas", true);
        GestionMesasPanel panel = new GestionMesasPanel(onCambio);
        dialog.setContentPane(panel);
        dialog.pack();
        dialog.setLocationRelativeTo(padre);
        dialog.setVisible(true);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        pnlListaMesas = new javax.swing.JPanel();
        lblTituloDirectorio = new javax.swing.JLabel();
        lblBuscar = new javax.swing.JLabel();
        txtBuscar = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblMesas = new javax.swing.JTable();
        lblConteo = new javax.swing.JLabel();
        btnRefrescar = new javax.swing.JButton();
        pnlDetallesMesa = new javax.swing.JPanel();
        pnlFormularioMesa = new javax.swing.JPanel();
        lblNumero = new javax.swing.JLabel();
        spnNumero = new javax.swing.JSpinner();
        lblCapacidad = new javax.swing.JLabel();
        spnCapacidad = new javax.swing.JSpinner();
        lblEstado = new javax.swing.JLabel();
        cmbEstado = new javax.swing.JComboBox();
        lblNotaCapacidad = new javax.swing.JLabel();
        btnNuevo = new javax.swing.JButton();
        btnGuardar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        pnlUnirMesas = new javax.swing.JPanel();
        lblInfoUnion = new javax.swing.JLabel();
        lblMesaPrincipal = new javax.swing.JLabel();
        lblMesaPrincipalValor = new javax.swing.JLabel();
        lblUnirCon = new javax.swing.JLabel();
        cmbMesasDisponibles = new javax.swing.JComboBox();
        btnUnir = new javax.swing.JButton();
        btnDesunir = new javax.swing.JButton();
        lblResultadoUnion = new javax.swing.JLabel();

        setBackground(new java.awt.Color(241, 245, 248));
        setPreferredSize(new java.awt.Dimension(920, 600));

        pnlHeader.setBackground(new java.awt.Color(27, 56, 134));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setText("GESTIÓN Y UNIÓN DE MESAS");

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        lblSubtitulo.setForeground(new java.awt.Color(230, 235, 248));
        lblSubtitulo.setText("Configuración de capacidades personalizadas y unión dinámica de mesas para comandas");

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblSubtitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 600, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(2, 2, 2)
                .addComponent(lblSubtitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(12, Short.MAX_VALUE))
        );

        pnlListaMesas.setBackground(new java.awt.Color(255, 255, 255));
        pnlListaMesas.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(200, 205, 215)));

        lblTituloDirectorio.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTituloDirectorio.setForeground(new java.awt.Color(27, 56, 134));
        lblTituloDirectorio.setText("Directorio de Mesas");

        lblBuscar.setText("Buscar:");

        txtBuscar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBuscarKeyReleased(evt);
            }
        });

        tblMesas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "N° Mesa", "Puestos Base", "Mesas Unidas", "Puestos Totales", "Estado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblMesas.setRowHeight(24);
        tblMesas.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblMesas.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblMesasMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblMesas);

        lblConteo.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        lblConteo.setText("Total mesas: 0");

        btnRefrescar.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnRefrescar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/ic_refrescar.png"))); // NOI18N
        btnRefrescar.setText("Refrescar");
        btnRefrescar.setActionCommand("Refrescar");
        btnRefrescar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefrescarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlListaMesasLayout = new javax.swing.GroupLayout(pnlListaMesas);
        pnlListaMesas.setLayout(pnlListaMesasLayout);
        pnlListaMesasLayout.setHorizontalGroup(
            pnlListaMesasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlListaMesasLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlListaMesasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(pnlListaMesasLayout.createSequentialGroup()
                        .addComponent(lblBuscar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtBuscar))
                    .addGroup(pnlListaMesasLayout.createSequentialGroup()
                        .addComponent(lblConteo, javax.swing.GroupLayout.DEFAULT_SIZE, 280, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnRefrescar, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlListaMesasLayout.createSequentialGroup()
                        .addComponent(lblTituloDirectorio, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlListaMesasLayout.setVerticalGroup(
            pnlListaMesasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlListaMesasLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTituloDirectorio, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlListaMesasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblBuscar)
                    .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlListaMesasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblConteo, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRefrescar, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        pnlDetallesMesa.setBackground(new java.awt.Color(241, 245, 248));

        pnlFormularioMesa.setBackground(new java.awt.Color(255, 255, 255));
        pnlFormularioMesa.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Configuración de Mesa", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 13), new java.awt.Color(27, 56, 134))); // NOI18N

        lblNumero.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblNumero.setText("Número de Mesa:");

        spnNumero.setModel(new javax.swing.SpinnerNumberModel(1, 1, null, 1));

        lblCapacidad.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblCapacidad.setText("Capacidad (puestos):");

        spnCapacidad.setModel(new javax.swing.SpinnerNumberModel(4, 1, null, 1));

        lblEstado.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblEstado.setText("Estado:");

        cmbEstado.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Libre", "Ocupada" }));

        lblNotaCapacidad.setFont(new java.awt.Font("Segoe UI", 2, 11)); // NOI18N
        lblNotaCapacidad.setForeground(new java.awt.Color(102, 102, 102));
        lblNotaCapacidad.setText("Capacidad personalizable libremente sin restricciones fijas.");

        btnNuevo.setBackground(new java.awt.Color(44, 108, 217));
        btnNuevo.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnNuevo.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/AddIcon.png"))); // NOI18N
        btnNuevo.setText("Nueva Mesa");
        btnNuevo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoActionPerformed(evt);
            }
        });

        btnGuardar.setBackground(new java.awt.Color(27, 56, 134));
        btnGuardar.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnGuardar.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/ic_guardar.png"))); // NOI18N
        btnGuardar.setText("Guardar");
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });

        btnEliminar.setBackground(new java.awt.Color(211, 47, 47));
        btnEliminar.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnEliminar.setForeground(new java.awt.Color(255, 255, 255));
        btnEliminar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/EliminarIcon.png"))); // NOI18N
        btnEliminar.setText("Eliminar");
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlFormularioMesaLayout = new javax.swing.GroupLayout(pnlFormularioMesa);
        pnlFormularioMesa.setLayout(pnlFormularioMesaLayout);
        pnlFormularioMesaLayout.setHorizontalGroup(
            pnlFormularioMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormularioMesaLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFormularioMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblNotaCapacidad, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(pnlFormularioMesaLayout.createSequentialGroup()
                        .addComponent(btnNuevo, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnGuardar, javax.swing.GroupLayout.DEFAULT_SIZE, 172, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlFormularioMesaLayout.createSequentialGroup()
                        .addGroup(pnlFormularioMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblNumero, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblCapacidad, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(pnlFormularioMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(spnNumero)
                            .addComponent(spnCapacidad)
                            .addComponent(cmbEstado, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap())
        );
        pnlFormularioMesaLayout.setVerticalGroup(
            pnlFormularioMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormularioMesaLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFormularioMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNumero, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(spnNumero, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFormularioMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCapacidad, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(spnCapacidad, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFormularioMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblNotaCapacidad, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlFormularioMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnNuevo, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlUnirMesas.setBackground(new java.awt.Color(255, 255, 255));
        pnlUnirMesas.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Unión Dinámica de Mesas (Sumar Puestos)", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 13), new java.awt.Color(27, 56, 134))); // NOI18N

        lblInfoUnion.setFont(new java.awt.Font("Segoe UI", 2, 13)); // NOI18N
        lblInfoUnion.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/link.png"))); // NOI18N
        lblInfoUnion.setText(" Une dos mesas para sumar automáticamente sus puestos en comandas.");

        lblMesaPrincipal.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblMesaPrincipal.setText("Mesa Principal:");

        lblMesaPrincipalValor.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblMesaPrincipalValor.setForeground(new java.awt.Color(27, 56, 134));
        lblMesaPrincipalValor.setText("(Seleccione una mesa)");

        lblUnirCon.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblUnirCon.setText("Unir con Mesa:");

        btnUnir.setBackground(new java.awt.Color(34, 139, 34));
        btnUnir.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnUnir.setForeground(new java.awt.Color(255, 255, 255));
        btnUnir.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/UnirMesas (1).png"))); // NOI18N
        btnUnir.setText(" Unir Mesas");
        btnUnir.setActionCommand(" Unir Mesas");
        btnUnir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUnirActionPerformed(evt);
            }
        });

        btnDesunir.setBackground(new java.awt.Color(230, 81, 0));
        btnDesunir.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnDesunir.setForeground(new java.awt.Color(255, 255, 255));
        btnDesunir.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/SepararMesas.png"))); // NOI18N
        btnDesunir.setText("Separar / Desunir");
        btnDesunir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDesunirActionPerformed(evt);
            }
        });

        lblResultadoUnion.setFont(new java.awt.Font("Segoe UI", 2, 11)); // NOI18N
        lblResultadoUnion.setForeground(new java.awt.Color(102, 102, 102));
        lblResultadoUnion.setText("Las mesas unidas se muestran combinadas en Comandas.");

        javax.swing.GroupLayout pnlUnirMesasLayout = new javax.swing.GroupLayout(pnlUnirMesas);
        pnlUnirMesas.setLayout(pnlUnirMesasLayout);
        pnlUnirMesasLayout.setHorizontalGroup(
            pnlUnirMesasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlUnirMesasLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlUnirMesasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblInfoUnion, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(pnlUnirMesasLayout.createSequentialGroup()
                        .addComponent(btnUnir, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnDesunir, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(pnlUnirMesasLayout.createSequentialGroup()
                        .addGroup(pnlUnirMesasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblMesaPrincipal, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblUnirCon, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(pnlUnirMesasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblMesaPrincipalValor, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbMesasDisponibles, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addComponent(lblResultadoUnion, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        pnlUnirMesasLayout.setVerticalGroup(
            pnlUnirMesasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlUnirMesasLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblInfoUnion, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlUnirMesasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblMesaPrincipal, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblMesaPrincipalValor, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlUnirMesasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblUnirCon, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbMesasDisponibles, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlUnirMesasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnUnir, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDesunir, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblResultadoUnion, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(110, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout pnlDetallesMesaLayout = new javax.swing.GroupLayout(pnlDetallesMesa);
        pnlDetallesMesa.setLayout(pnlDetallesMesaLayout);
        pnlDetallesMesaLayout.setHorizontalGroup(
            pnlDetallesMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlFormularioMesa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlUnirMesas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlDetallesMesaLayout.setVerticalGroup(
            pnlDetallesMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDetallesMesaLayout.createSequentialGroup()
                .addComponent(pnlFormularioMesa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlUnirMesas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlListaMesas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlDetallesMesa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlListaMesas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlDetallesMesa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void txtBuscarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscarKeyReleased
        filtrarMesas(txtBuscar.getText());
    }//GEN-LAST:event_txtBuscarKeyReleased

    private void tblMesasMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblMesasMouseClicked
        int fila = tblMesas.getSelectedRow();
        if (fila >= 0) {
            seleccionarMesa(mesaTableModel.getMesaAt(fila));
        }
    }//GEN-LAST:event_tblMesasMouseClicked

    private void btnRefrescarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefrescarActionPerformed
        cargarMesasDesdeBD();
    }//GEN-LAST:event_btnRefrescarActionPerformed

    private void btnNuevoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoActionPerformed
        int proximoNumero = 1;
        if (listaTodasLasMesas != null && !listaTodasLasMesas.isEmpty()) {
            for (Mesa m : listaTodasLasMesas) {
                if (m.getIdMesa() >= proximoNumero) {
                    proximoNumero = m.getIdMesa() + 1;
                }
            }
        }
        spnNumero.setValue(proximoNumero);
        spnCapacidad.setValue(4);
        cmbEstado.setSelectedItem("Libre");
        tblMesas.clearSelection();
        seleccionarMesa(null);
        lblMesaPrincipalValor.setText("Nueva Mesa " + proximoNumero + " (en preparación)");
        btnGuardar.setText("💾 Crear Mesa " + proximoNumero);
    }//GEN-LAST:event_btnNuevoActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        int numero = (Integer) spnNumero.getValue();
        int capacidad = (Integer) spnCapacidad.getValue();
        String estado = (String) cmbEstado.getSelectedItem();

        if (capacidad <= 0) {
            JOptionPane.showMessageDialog(this,
                    "La capacidad debe ser un número entero mayor que 0.",
                    "Capacidad Inválida",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Mesa m = new Mesa();
            if (mesaSeleccionada != null) {
                m.setIdMesa(mesaSeleccionada.getIdMesa());
            }
            m.setNumeroMesa(numero);
            m.setCapacidad(capacidad);
            m.setEstado(estado);

            gestionComandas.guardarMesa(m);
            JOptionPane.showMessageDialog(this,
                    "Mesa " + numero + " guardada exitosamente con capacidad de " + capacidad + " puestos.",
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);
            cargarMesasDesdeBD();
            notificarCambios();
        } catch (ReglaNegocioException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Validación",
                    JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al guardar la mesa en la base de datos:\n" + ex.getMessage(),
                    "Error SQL",
                    JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        if (mesaSeleccionada == null) {
            JOptionPane.showMessageDialog(this,
                    "Por favor, seleccione la mesa que desea eliminar.",
                    "Selección Requerida",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar la Mesa " + mesaSeleccionada.getIdMesa() + "?\n" +
                "Si la mesa tiene uniones activas, estas se separarán automáticamente.",
                "Confirmar Eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                gestionComandas.eliminarMesa(mesaSeleccionada.getIdMesa());
                JOptionPane.showMessageDialog(this,
                        "Mesa " + mesaSeleccionada.getIdMesa() + " eliminada correctamente.",
                        "Mesa Eliminada",
                        JOptionPane.INFORMATION_MESSAGE);
                mesaSeleccionada = null;
                cargarMesasDesdeBD();
                notificarCambios();
            } catch (ReglaNegocioException ex) {
                JOptionPane.showMessageDialog(this,
                        ex.getMessage(),
                        "Operación no Permitida",
                        JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error al eliminar la mesa:\n" + ex.getMessage(),
                        "Error SQL",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnUnirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUnirActionPerformed
        if (mesaSeleccionada == null) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione primero la mesa principal en la tabla.",
                    "Mesa Principal Requerida",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Mesa secundaria = (Mesa) cmbMesasDisponibles.getSelectedItem();
        if (secundaria == null) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione la segunda mesa que desea unir.",
                    "Mesa a Unir Requerida",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            gestionComandas.unirMesas(mesaSeleccionada.getIdMesa(), secundaria.getIdMesa());
            int puestosTotales = mesaSeleccionada.getCapacidad() + secundaria.getCapacidad();
            JOptionPane.showMessageDialog(this,
                    "¡Mesas unidas con éxito!\n\n" +
                    "La Mesa " + mesaSeleccionada.getIdMesa() + " (" + mesaSeleccionada.getCapacidad() + " puestos) y la Mesa " +
                    secundaria.getIdMesa() + " (" + secundaria.getCapacidad() + " puestos)\n" +
                    "ahora operan juntas como una sola mesa con " + puestosTotales + " puestos disponibles en comandas.",
                    "Unión de Mesas Exitosa",
                    JOptionPane.INFORMATION_MESSAGE);
            cargarMesasDesdeBD();
            notificarCambios();
        } catch (ReglaNegocioException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "No se pudo Unir",
                    JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al unir mesas en la base de datos:\n" + ex.getMessage(),
                    "Error SQL",
                    JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnUnirActionPerformed

    private void btnDesunirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDesunirActionPerformed
        if (mesaSeleccionada == null) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione la mesa que desea separar.",
                    "Selección Requerida",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Desea separar y desunir la Mesa " + mesaSeleccionada.getIdMesa() + "?\n" +
                "Cada mesa volverá a operar de forma independiente con sus puestos originales.",
                "Confirmar Separación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (mesaSeleccionada.getIdMesaPadre() != null) {
                    gestionComandas.desunirMesa(mesaSeleccionada.getIdMesa());
                } else {
                    gestionComandas.desunirTodasLasMesas(mesaSeleccionada.getIdMesa());
                }
                JOptionPane.showMessageDialog(this,
                        "Las mesas fueron separadas correctamente y vuelven a estar libres.",
                        "Mesas Separadas",
                        JOptionPane.INFORMATION_MESSAGE);
                cargarMesasDesdeBD();
                notificarCambios();
            } catch (ReglaNegocioException ex) {
                JOptionPane.showMessageDialog(this,
                        ex.getMessage(),
                        "No se pudo Separar",
                        JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error al desunir mesas:\n" + ex.getMessage(),
                        "Error SQL",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnDesunirActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDesunir;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnNuevo;
    private javax.swing.JButton btnRefrescar;
    private javax.swing.JButton btnUnir;
    private javax.swing.JComboBox cmbEstado;
    private javax.swing.JComboBox cmbMesasDisponibles;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblBuscar;
    private javax.swing.JLabel lblCapacidad;
    private javax.swing.JLabel lblConteo;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblInfoUnion;
    private javax.swing.JLabel lblMesaPrincipal;
    private javax.swing.JLabel lblMesaPrincipalValor;
    private javax.swing.JLabel lblNotaCapacidad;
    private javax.swing.JLabel lblNumero;
    private javax.swing.JLabel lblResultadoUnion;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTituloDirectorio;
    private javax.swing.JLabel lblUnirCon;
    private javax.swing.JPanel pnlDetallesMesa;
    private javax.swing.JPanel pnlFormularioMesa;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlListaMesas;
    private javax.swing.JPanel pnlUnirMesas;
    private javax.swing.JSpinner spnCapacidad;
    private javax.swing.JSpinner spnNumero;
    private javax.swing.JTable tblMesas;
    private javax.swing.JTextField txtBuscar;
    // End of variables declaration//GEN-END:variables
}
