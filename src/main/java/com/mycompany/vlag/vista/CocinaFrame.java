/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.vlag.vista;

import com.mycompany.vlag.modelo.DetallePedido;
import com.mycompany.vlag.modelo.Pedido;
import com.mycompany.vlag.servicio.GestionComandas;
import com.mycompany.vlag.servicio.ReglaNegocioException;
import java.awt.Toolkit;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

/**
 * Pantalla de Cocina / KDS (Kitchen Display System) - VEGALIA
 * @author cj
 */
public class CocinaFrame extends javax.swing.JFrame {

    private final GestionComandas gestionComandas;
    private DefaultTableModel modeloPendientes;
    private DefaultTableModel modeloEnPreparacion;
    private List<Pedido> listaPendientes;
    private List<Pedido> listaEnPreparacion;
    private Timer timerCocina;
    private final DateTimeFormatter formateador = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * Creates new form CocinaFrame
     */
    public CocinaFrame() {
        this.gestionComandas = new GestionComandas();
        this.listaPendientes = new ArrayList<>();
        this.listaEnPreparacion = new ArrayList<>();
        initComponents();
        inicializarCocina();
    }

    private void inicializarCocina() {
        this.setLocationRelativeTo(null);
        com.mycompany.vlag.util.IconoUtil.aplicarIcono(this);

        // 1. Configurar Modelos de las dos tablas
        String[] columnas = {"ID", "Ubicación", "Mesero", "Hora"};
        modeloPendientes = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblPendientes.setModel(modeloPendientes);

        modeloEnPreparacion = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblEnPreparacion.setModel(modeloEnPreparacion);

        // 2. Eventos al hacer clic en las tablas para ver el ticket
        tblPendientes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int fila = tblPendientes.getSelectedRow();
                if (fila >= 0 && fila < listaPendientes.size()) {
                    tblEnPreparacion.clearSelection();
                    mostrarTicket(listaPendientes.get(fila));
                }
            }
        });

        tblEnPreparacion.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int fila = tblEnPreparacion.getSelectedRow();
                if (fila >= 0 && fila < listaEnPreparacion.size()) {
                    tblPendientes.clearSelection();
                    mostrarTicket(listaEnPreparacion.get(fila));
                }
            }
        });

        // 3. Carga inicial de datos
        cargarComandasCocina();

        // 4. Temporizador de actualización cada 8 segundos
        timerCocina = new Timer(8000, e -> cargarComandasCocinaSilencioso());
        timerCocina.start();

        this.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                if (timerCocina != null && timerCocina.isRunning()) {
                    timerCocina.stop();
                }
            }
        });
    }

    public void cargarComandasCocina() {
        try {
            List<Pedido> todas = gestionComandas.listarComandas();
            actualizarTablas(todas);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar pedidos de cocina: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarComandasCocinaSilencioso() {
        try {
            List<Pedido> todas = gestionComandas.listarComandas();
            actualizarTablas(todas);
        } catch (SQLException ex) {
            // Silencioso en fondo
        }
    }

    private void actualizarTablas(List<Pedido> todas) {
        listaPendientes.clear();
        listaEnPreparacion.clear();
        modeloPendientes.setRowCount(0);
        modeloEnPreparacion.setRowCount(0);

        for (Pedido p : todas) {
            String ubicacion = ("Mesa".equalsIgnoreCase(p.getTipoPedido()) && p.getNumeroMesa() != null)
                    ? "Mesa #" + p.getNumeroMesa() : p.getTipoPedido();
            String hora = (p.getFechaHora() != null) ? p.getFechaHora().format(formateador) : "--:--";
            String mesero = (p.getNombreEmpleado() != null) ? p.getNombreEmpleado() : "Mesero";

            if ("Pendiente".equalsIgnoreCase(p.getEstado())) {
                listaPendientes.add(p);
                modeloPendientes.addRow(new Object[]{"#" + p.getIdPedido(), ubicacion, mesero, hora});
            } else if ("En Preparación".equalsIgnoreCase(p.getEstado())) {
                listaEnPreparacion.add(p);
                modeloEnPreparacion.addRow(new Object[]{"#" + p.getIdPedido(), ubicacion, mesero, hora});
            }
        }
    }

    private void mostrarTicket(Pedido p) {
        if (p == null) return;
        try {
            List<DetallePedido> detalles = gestionComandas.obtenerDetallesComanda(p.getIdPedido());
            StringBuilder sb = new StringBuilder();
            sb.append("========================================================================================\n");
            String ubicacion = ("Mesa".equalsIgnoreCase(p.getTipoPedido()) && p.getNumeroMesa() != null)
                    ? "MESA #" + p.getNumeroMesa() : p.getTipoPedido().toUpperCase();
            sb.append("   COMANDA #").append(p.getIdPedido())
              .append("   |   UBICACIÓN: ").append(ubicacion)
              .append("   |   ESTADO: ").append(p.getEstado().toUpperCase())
              .append("   |   MESERO: ").append(p.getNombreEmpleado() != null ? p.getNombreEmpleado() : "N/A")
              .append("\n");
            sb.append("========================================================================================\n");
            sb.append(String.format(" %-6s  %-35s  %s\n", "CANT.", "PLATILLO / BEBIDA", "INDICACIONES ESPECIALES A COCINA"));
            sb.append("----------------------------------------------------------------------------------------\n");

            for (DetallePedido d : detalles) {
                String nota = (d.getNotas() != null && !d.getNotas().trim().isEmpty())
                        ? ">> " + d.getNotas().trim().toUpperCase() + " <<" : "(Sin notas)";
                sb.append(String.format(" [ %2d ]   %-35s  %s\n", d.getCantidad(), d.getNombreProducto(), nota));
            }
            sb.append("========================================================================================");
            txtTicket.setText(sb.toString());

        } catch (SQLException e) {
            txtTicket.setText("Error al cargar detalles de la comanda #" + p.getIdPedido() + ": " + e.getMessage());
        }
    }

    private void empezarCocinar() {
        int fila = tblPendientes.getSelectedRow();
        if (fila < 0 || fila >= listaPendientes.size()) {
            JOptionPane.showMessageDialog(this, "Seleccione un pedido de la lista 'Pendientes' para comenzar a cocinar.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Pedido p = listaPendientes.get(fila);
        try {
            gestionComandas.cambiarEstadoComanda(p.getIdPedido(), "En Preparación");
            cargarComandasCocina();
            JOptionPane.showMessageDialog(this, "Comanda #" + p.getIdPedido() + " tomada. ¡A los fogones!", "En Preparación", JOptionPane.INFORMATION_MESSAGE);
        } catch (ReglaNegocioException | SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void marcarListo() {
        int fila = tblEnPreparacion.getSelectedRow();
        if (fila < 0 || fila >= listaEnPreparacion.size()) {
            JOptionPane.showMessageDialog(this, "Seleccione un pedido de la lista 'En Preparación' para marcarlo como terminado.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Pedido p = listaEnPreparacion.get(fila);
        try {
            gestionComandas.cambiarEstadoComanda(p.getIdPedido(), "Listo");
            Toolkit.getDefaultToolkit().beep();
            cargarComandasCocina();
            JOptionPane.showMessageDialog(this, "¡Comanda #" + p.getIdPedido() + " LISTA!\nSe ha notificado al mesero para servir.", "Plato Listo", JOptionPane.INFORMATION_MESSAGE);
        } catch (ReglaNegocioException | SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        lblStatusCocina = new javax.swing.JLabel();
        btnRefrescar = new javax.swing.JButton();
        pnlPendientes = new javax.swing.JPanel();
        jScrollPanePendientes = new javax.swing.JScrollPane();
        tblPendientes = new javax.swing.JTable();
        btnEmpezarCocinar = new javax.swing.JButton();
        pnlEnPreparacion = new javax.swing.JPanel();
        jScrollPaneEnPreparacion = new javax.swing.JScrollPane();
        tblEnPreparacion = new javax.swing.JTable();
        btnMarcarListo = new javax.swing.JButton();
        pnlTicket = new javax.swing.JPanel();
        jScrollPaneTicket = new javax.swing.JScrollPane();
        txtTicket = new javax.swing.JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Vegalia - Pantalla de Cocina (KDS)");
        setResizable(false);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(27, 94, 32));
        lblTitulo.setText("👨‍🍳 VEGALIA - MONITOR DE COCINA (KDS)");
        getContentPane().add(lblTitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 12, 480, 32));

        lblStatusCocina.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        lblStatusCocina.setForeground(new java.awt.Color(102, 102, 102));
        lblStatusCocina.setText("🟢 Cocina en línea (Auto-refresco 10s)");
        getContentPane().add(lblStatusCocina, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 18, 350, 24));

        btnRefrescar.setText("🔄 Refrescar");
        btnRefrescar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefrescarActionPerformed(evt);
            }
        });
        getContentPane().add(btnRefrescar, new org.netbeans.lib.awtextra.AbsoluteConstraints(925, 14, 135, 30));

        pnlPendientes.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "1. Nuevos Pedidos (Pendientes por Cocinar)", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 12))); // NOI18N
        pnlPendientes.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblPendientes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Comanda", "Ubicación", "Mesero", "Hora"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPanePendientes.setViewportView(tblPendientes);

        pnlPendientes.add(jScrollPanePendientes, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 24, 485, 275));

        btnEmpezarCocinar.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnEmpezarCocinar.setForeground(new java.awt.Color(204, 85, 0));
        btnEmpezarCocinar.setText("🔥 EMPEZAR A COCINAR (A LOS FOGONES)");
        btnEmpezarCocinar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEmpezarCocinarActionPerformed(evt);
            }
        });
        pnlPendientes.add(btnEmpezarCocinar, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 310, 485, 40));

        getContentPane().add(pnlPendientes, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 52, 515, 365));

        pnlEnPreparacion.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "2. En Preparación (En los Fogones)", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 12))); // NOI18N
        pnlEnPreparacion.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblEnPreparacion.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Comanda", "Ubicación", "Mesero", "Hora"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPaneEnPreparacion.setViewportView(tblEnPreparacion);

        pnlEnPreparacion.add(jScrollPaneEnPreparacion, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 24, 485, 275));

        btnMarcarListo.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnMarcarListo.setForeground(new java.awt.Color(27, 94, 32));
        btnMarcarListo.setText("🍽️ ¡PLATILLOS LISTOS! (AVISAR AL MESERO)");
        btnMarcarListo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMarcarListoActionPerformed(evt);
            }
        });
        pnlEnPreparacion.add(btnMarcarListo, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 310, 485, 40));

        getContentPane().add(pnlEnPreparacion, new org.netbeans.lib.awtextra.AbsoluteConstraints(545, 52, 515, 365));

        pnlTicket.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "3. Ticket Detallado e Indicaciones de Cocina (Selecciona un pedido para ver qué cocinar)", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 12))); // NOI18N
        pnlTicket.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtTicket.setEditable(false);
        txtTicket.setColumns(20);
        txtTicket.setFont(new java.awt.Font("Monospaced", 1, 13)); // NOI18N
        txtTicket.setRows(5);
        txtTicket.setText("========================================================================\n SELECCIONA UNA COMANDA DE LAS TABLAS SUPERIORES PARA VER EL TICKET\n========================================================================");
        jScrollPaneTicket.setViewportView(txtTicket);

        pnlTicket.add(jScrollPaneTicket, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 24, 1010, 175));

        getContentPane().add(pnlTicket, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 425, 1040, 215));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefrescarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefrescarActionPerformed
        cargarComandasCocina();
    }//GEN-LAST:event_btnRefrescarActionPerformed

    private void btnEmpezarCocinarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEmpezarCocinarActionPerformed
        empezarCocinar();
    }//GEN-LAST:event_btnEmpezarCocinarActionPerformed

    private void btnMarcarListoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMarcarListoActionPerformed
        marcarListo();
    }//GEN-LAST:event_btnMarcarListoActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(CocinaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new CocinaFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEmpezarCocinar;
    private javax.swing.JButton btnMarcarListo;
    private javax.swing.JButton btnRefrescar;
    private javax.swing.JScrollPane jScrollPaneEnPreparacion;
    private javax.swing.JScrollPane jScrollPanePendientes;
    private javax.swing.JScrollPane jScrollPaneTicket;
    private javax.swing.JLabel lblStatusCocina;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlEnPreparacion;
    private javax.swing.JPanel pnlPendientes;
    private javax.swing.JPanel pnlTicket;
    private javax.swing.JTable tblEnPreparacion;
    private javax.swing.JTable tblPendientes;
    private javax.swing.JTextArea txtTicket;
    // End of variables declaration//GEN-END:variables
}
