/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.vlag.vista;

import com.mycompany.vlag.modelo.Cliente;
import com.mycompany.vlag.servicio.GestionComandas;
import com.mycompany.vlag.servicio.ReglaNegocioException;
import com.mycompany.vlag.vista.modelos.ClienteTableModel;
import java.awt.Frame;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;

/**
 * Panel visual para modificar o eliminar clientes existentes.
 * Compatible al 100% con el diseñador visual (Matisse GUI Builder) de Apache NetBeans.
 * 
 * @author VLAG Team
 */
public class GestionClientesPanel extends javax.swing.JPanel {

    private final GestionComandas gestionComandas;
    private final ClienteTableModel clienteTableModel;
    private List<Cliente> listaTodosLosClientes;
    private Cliente clienteSeleccionado;
    private Runnable callbackAlCambiar;

    /**
     * Constructor por defecto para el diseñador visual de NetBeans.
     */
    public GestionClientesPanel() {
        this(null, null);
    }

    /**
     * Constructor con cliente inicial y callback de actualización.
     */
    public GestionClientesPanel(Cliente inicial, Runnable onCambio) {
        this.gestionComandas = new GestionComandas();
        this.clienteTableModel = new ClienteTableModel();
        this.listaTodosLosClientes = new ArrayList<>();
        this.callbackAlCambiar = onCambio;

        initComponents();
        inicializarTabla();
        cargarClientesDesdeBD();

        if (inicial != null) {
            seleccionarCliente(inicial);
        }
    }

    private void inicializarTabla() {
        tblClientes.setModel(clienteTableModel);
        tblClientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblClientes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int fila = tblClientes.getSelectedRow();
                if (fila >= 0) {
                    seleccionarCliente(clienteTableModel.getClienteAt(fila));
                }
            }
        });
    }

    public void setCallbackAlCambiar(Runnable onCambio) {
        this.callbackAlCambiar = onCambio;
    }

    public Cliente getClienteSeleccionado() {
        return clienteSeleccionado;
    }

    public void cargarClientesDesdeBD() {
        try {
            listaTodosLosClientes = gestionComandas.listarClientes();
            filtrarClientes(txtBuscar.getText());
            lblConteo.setText("Total clientes: " + (listaTodosLosClientes != null ? listaTodosLosClientes.size() : 0));

            if (listaTodosLosClientes != null && !listaTodosLosClientes.isEmpty() && clienteSeleccionado == null) {
                seleccionarCliente(listaTodosLosClientes.get(0));
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar clientes desde la base de datos:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filtrarClientes(String filtro) {
        if (filtro == null || filtro.trim().isEmpty()) {
            clienteTableModel.setClientes(listaTodosLosClientes);
            return;
        }
        String f = filtro.trim().toLowerCase();
        List<Cliente> filtrados = new ArrayList<>();
        for (Cliente c : listaTodosLosClientes) {
            boolean coincideCedula = c.getCedula() != null && c.getCedula().toLowerCase().contains(f);
            boolean coincideNombre = c.getNombre() != null && c.getNombre().toLowerCase().contains(f);
            if (coincideCedula || coincideNombre) {
                filtrados.add(c);
            }
        }
        clienteTableModel.setClientes(filtrados);
    }

    private void seleccionarCliente(Cliente cliente) {
        this.clienteSeleccionado = cliente;
        if (cliente == null) {
            txtCedula.setText("");
            txtNombre.setText("");
            btnGuardar.setEnabled(false);
            btnEliminar.setEnabled(false);
            return;
        }

        txtCedula.setText(cliente.getCedula() != null ? cliente.getCedula() : "");
        txtNombre.setText(cliente.getNombre() != null ? cliente.getNombre() : "");

        boolean esRapido = "0".equals(cliente.getCedula()) || 
                           (cliente.getNombre() != null && (cliente.getNombre().toLowerCase().contains("cliente r") || cliente.getNombre().toLowerCase().contains("consumidor")));
        txtCedula.setEnabled(!esRapido);
        btnEliminar.setEnabled(!esRapido);
        btnGuardar.setEnabled(true);
        btnGuardar.setText("💾 Modificar Cliente #" + cliente.getIdCliente());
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

    public static void mostrarEnDialogo(java.awt.Component padre, Cliente inicial, Runnable onCambio) {
        Frame owner = JOptionPane.getFrameForComponent(padre);
        JDialog dialog = new JDialog(owner, "VLAG - Modificar o Borrar Cliente", true);
        GestionClientesPanel panel = new GestionClientesPanel(inicial, onCambio);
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
        pnlListaClientes = new javax.swing.JPanel();
        lblTituloDirectorio = new javax.swing.JLabel();
        lblBuscar = new javax.swing.JLabel();
        txtBuscar = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblClientes = new javax.swing.JTable();
        lblConteo = new javax.swing.JLabel();
        btnRefrescar = new javax.swing.JButton();
        pnlFormularioCliente = new javax.swing.JPanel();
        lblInfo = new javax.swing.JLabel();
        lblCedula = new javax.swing.JLabel();
        txtCedula = new javax.swing.JTextField();
        lblNombre = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        lblAviso = new javax.swing.JLabel();
        btnGuardar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();

        setBackground(new java.awt.Color(241, 245, 248));
        setPreferredSize(new java.awt.Dimension(880, 520));

        pnlHeader.setBackground(new java.awt.Color(27, 56, 134));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setText("MODIFICAR O BORRAR CLIENTE");

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        lblSubtitulo.setForeground(new java.awt.Color(230, 235, 248));
        lblSubtitulo.setText("Edición de Cédula y Nombre, y eliminación de clientes creados por equivocación");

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

        pnlListaClientes.setBackground(new java.awt.Color(255, 255, 255));
        pnlListaClientes.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(200, 205, 215)));

        lblTituloDirectorio.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTituloDirectorio.setForeground(new java.awt.Color(27, 56, 134));
        lblTituloDirectorio.setText("Directorio de Clientes");

        lblBuscar.setText("Buscar:");

        txtBuscar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBuscarKeyReleased(evt);
            }
        });

        tblClientes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Cédula", "Nombre y Apellido", "Tipo"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblClientes.setRowHeight(24);
        tblClientes.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblClientes.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblClientesMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblClientes);

        lblConteo.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        lblConteo.setText("Total clientes: 0");

        btnRefrescar.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnRefrescar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/ic_refrescar.png"))); // NOI18N
        btnRefrescar.setText("Refrescar");
        btnRefrescar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefrescarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlListaClientesLayout = new javax.swing.GroupLayout(pnlListaClientes);
        pnlListaClientes.setLayout(pnlListaClientesLayout);
        pnlListaClientesLayout.setHorizontalGroup(
            pnlListaClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlListaClientesLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlListaClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(pnlListaClientesLayout.createSequentialGroup()
                        .addComponent(lblBuscar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtBuscar))
                    .addGroup(pnlListaClientesLayout.createSequentialGroup()
                        .addComponent(lblConteo, javax.swing.GroupLayout.DEFAULT_SIZE, 254, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnRefrescar, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlListaClientesLayout.createSequentialGroup()
                        .addComponent(lblTituloDirectorio, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlListaClientesLayout.setVerticalGroup(
            pnlListaClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlListaClientesLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTituloDirectorio, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlListaClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblBuscar)
                    .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlListaClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblConteo, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRefrescar, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        pnlFormularioCliente.setBackground(new java.awt.Color(255, 255, 255));
        pnlFormularioCliente.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Edición del Cliente Seleccionado", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 13), new java.awt.Color(27, 56, 134))); // NOI18N

        lblInfo.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        lblInfo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/EditIcon.png"))); // NOI18N
        lblInfo.setText("Corrige errores en C.I. / Nombre o elimina clientes creados por error.");

        lblCedula.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblCedula.setText("Cédula de Identidad:");

        lblNombre.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblNombre.setText("Nombre y Apellido:");

        lblAviso.setFont(new java.awt.Font("Segoe UI", 2, 11)); // NOI18N
        lblAviso.setForeground(new java.awt.Color(102, 102, 102));
        lblAviso.setText("Nota: El 'Cliente Rápido' (C.I. 0) es un registro protegido del sistema.");

        btnGuardar.setBackground(new java.awt.Color(27, 56, 134));
        btnGuardar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnGuardar.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/EditCliente.png"))); // NOI18N
        btnGuardar.setText("Modificar Cliente");
        btnGuardar.setActionCommand(" Modificar Cliente");
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });

        btnEliminar.setBackground(new java.awt.Color(211, 47, 47));
        btnEliminar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnEliminar.setForeground(new java.awt.Color(255, 255, 255));
        btnEliminar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/EliminarCliente.png"))); // NOI18N
        btnEliminar.setText("Eliminar Cliente");
        btnEliminar.setToolTipText("");
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlFormularioClienteLayout = new javax.swing.GroupLayout(pnlFormularioCliente);
        pnlFormularioCliente.setLayout(pnlFormularioClienteLayout);
        pnlFormularioClienteLayout.setHorizontalGroup(
            pnlFormularioClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormularioClienteLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFormularioClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblInfo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(pnlFormularioClienteLayout.createSequentialGroup()
                        .addComponent(btnGuardar, javax.swing.GroupLayout.DEFAULT_SIZE, 208, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlFormularioClienteLayout.createSequentialGroup()
                        .addGroup(pnlFormularioClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblCedula, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(pnlFormularioClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtCedula)
                            .addComponent(txtNombre)))
                    .addComponent(lblAviso, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        pnlFormularioClienteLayout.setVerticalGroup(
            pnlFormularioClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormularioClienteLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnlFormularioClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCedula, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCedula, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlFormularioClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(lblAviso, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnlFormularioClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(199, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlListaClientes, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlFormularioCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlListaClientes, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlFormularioCliente, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void txtBuscarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscarKeyReleased
        filtrarClientes(txtBuscar.getText());
    }//GEN-LAST:event_txtBuscarKeyReleased

    private void tblClientesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblClientesMouseClicked
        int fila = tblClientes.getSelectedRow();
        if (fila >= 0) {
            seleccionarCliente(clienteTableModel.getClienteAt(fila));
        }
    }//GEN-LAST:event_tblClientesMouseClicked

    private void btnRefrescarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefrescarActionPerformed
        cargarClientesDesdeBD();
    }//GEN-LAST:event_btnRefrescarActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        if (clienteSeleccionado == null) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione un cliente para modificar.",
                    "Selección Requerida",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String cedulaStr = txtCedula.getText().trim();
        String nombre = txtNombre.getText().trim();

        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "El nombre del cliente no puede estar vacío.",
                    "Campo Requerido",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (cedulaStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "La cédula del cliente es obligatoria.",
                    "Campo Requerido",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            clienteSeleccionado.setCedula(cedulaStr);
            clienteSeleccionado.setNombre(nombre);
            gestionComandas.guardarCliente(clienteSeleccionado);
            JOptionPane.showMessageDialog(this,
                    "Cliente modificado exitosamente:\n" + nombre + " (C.I. " + cedulaStr + ")",
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);
            cargarClientesDesdeBD();
            notificarCambios();
        } catch (ReglaNegocioException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Validación",
                    JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al actualizar el cliente en la base de datos:\n" + ex.getMessage(),
                    "Error SQL",
                    JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        if (clienteSeleccionado == null) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione el cliente que desea eliminar.",
                    "Selección Requerida",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if ("0".equals(clienteSeleccionado.getCedula()) || 
            (clienteSeleccionado.getNombre() != null && clienteSeleccionado.getNombre().toLowerCase().contains("cliente r"))) {
            JOptionPane.showMessageDialog(this,
                    "El registro de 'Cliente Rápido' no puede ser eliminado.",
                    "Operación no Permitida",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar al cliente?\n\n" +
                "Nombre: " + clienteSeleccionado.getNombre() + "\n" +
                "C.I.: " + clienteSeleccionado.getCedula() + "\n\n" +
                "Esta acción no se puede deshacer.",
                "Confirmar Eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                gestionComandas.eliminarCliente(clienteSeleccionado.getIdCliente());
                JOptionPane.showMessageDialog(this,
                        "Cliente eliminado exitosamente.",
                        "Cliente Eliminado",
                        JOptionPane.INFORMATION_MESSAGE);
                clienteSeleccionado = null;
                cargarClientesDesdeBD();
                notificarCambios();
            } catch (ReglaNegocioException ex) {
                JOptionPane.showMessageDialog(this,
                        ex.getMessage(),
                        "No se pudo Eliminar",
                        JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error al eliminar cliente de la base de datos:\n" + ex.getMessage(),
                        "Error SQL",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnEliminarActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnRefrescar;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblAviso;
    private javax.swing.JLabel lblBuscar;
    private javax.swing.JLabel lblCedula;
    private javax.swing.JLabel lblConteo;
    private javax.swing.JLabel lblInfo;
    private javax.swing.JLabel lblNombre;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTituloDirectorio;
    private javax.swing.JPanel pnlFormularioCliente;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlListaClientes;
    private javax.swing.JTable tblClientes;
    private javax.swing.JTextField txtBuscar;
    private javax.swing.JTextField txtCedula;
    private javax.swing.JTextField txtNombre;
    // End of variables declaration//GEN-END:variables
}
