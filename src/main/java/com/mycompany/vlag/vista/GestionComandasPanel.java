/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.vlag.vista;

import java.awt.Dimension;

import com.mycompany.vlag.modelo.Cliente;
import com.mycompany.vlag.modelo.DetallePedido;
import com.mycompany.vlag.modelo.Mesa;
import com.mycompany.vlag.modelo.Pedido;
import com.mycompany.vlag.modelo.Producto;
import com.mycompany.vlag.modelo.Usuario;
import com.mycompany.vlag.servicio.GestionComandas;
import com.mycompany.vlag.servicio.ReglaNegocioException;
import com.mycompany.vlag.vista.modelos.DetallePedidoTableModel;
import com.mycompany.vlag.vista.modelos.PedidoTableModel;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.Timer;
import java.awt.event.HierarchyEvent;
import java.awt.event.HierarchyListener;

/**
 *
 * @author yorkodev
 */
public class GestionComandasPanel extends javax.swing.JPanel {


    private final GestionComandas gestionComandas;
    private DetallePedidoTableModel detalleTableModel;
    private PedidoTableModel pedidoTableModel;
    private Usuario usuarioActual;
    private Timer timerRefresco;
    private CocinaFrame cocinaFrame;

    /**
     * Creates new form GestionComandasPanel
     */
    public GestionComandasPanel(Usuario usuario) {
        this.usuarioActual = (usuario != null)
                ? usuario
                : new Usuario(1, "Administrador Sistema", "V-00000000", "04140000000", "Local Vegalia", "admin", "Administrador", "Activo");
        this.gestionComandas = new GestionComandas();
        initComponents();
        dimensionarPanelAdaptable();
        inicializarLogica();
    }

    public GestionComandasPanel() {
        this(null);
    }

    private void inicializarLogica() {
        this.setBackground(new java.awt.Color(241, 245, 248));
        String rol = (usuarioActual != null && usuarioActual.getRol() != null && !usuarioActual.getRol().trim().isEmpty()) 
                ? usuarioActual.getRol().trim() : "Usuario";
        if ("admin".equalsIgnoreCase(rol)) {
            rol = "Administrador";
        } else {
            rol = Character.toUpperCase(rol.charAt(0)) + rol.substring(1).toLowerCase();
        }
        String nombre = (usuarioActual != null && usuarioActual.getNombre() != null) ? usuarioActual.getNombre() : "Personal";
        lblMeseroEnTurno.setText("👤 " + rol + ": " + nombre);

        boolean esAdministrador = "Administrador".equalsIgnoreCase(rol);
        boolean abreCocina = esAdministrador || "Cocina".equalsIgnoreCase(rol) || "Mesero".equalsIgnoreCase(rol);
        btnMonitorCocina1.setVisible(abreCocina);
        btnReporteComandas.setVisible(esAdministrador);

        // 1. Configurar Modelos de las Tablas
        detalleTableModel = new DetallePedidoTableModel();
        tblDetalles.setModel(detalleTableModel);
        optimizarTablaDetalles();

        pedidoTableModel = new PedidoTableModel();
        tblComandas.setModel(pedidoTableModel);
        optimizarTablaComandas();

        // 2. Cargar datos iniciales desde la base de datos MariaDB
        cargarClientes();
        cargarMesas();
        cargarProductos();
        cargarComandas();

        // 3. Selección por defecto de Consumidor Final si no hay selección
        seleccionarConsumidorFinal();

        // 4. Atajos ergonómicos de teclado:
        // Enter en cédula -> busca cliente
        txtBuscarCedula.addActionListener(e -> buscarClientePorCedula());

        // Enter en notas de cocina -> agrega el platillo de inmediato sin usar el ratón
        txtNotas.addActionListener(e -> agregarPlatillo());

        // Tecla Suprimir/Delete en la tabla de detalles -> quita el platillo seleccionado
        tblDetalles.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DELETE) {
                    quitarPlatillo();
                }
            }
        });

        // 5. Monitoreo visual interactivo al hacer clic en la tabla de comandas
        tblComandas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int fila = tblComandas.getSelectedRow();
                if (fila >= 0) {
                    Pedido p = pedidoTableModel.getPedidoEn(fila);
                    if (p != null) {
                        String ubicacion = ("Mesa".equalsIgnoreCase(p.getTipoPedido()) && p.getNumeroMesa() != null) 
                                ? "Mesa #" + p.getNumeroMesa() : p.getTipoPedido();
                        lblNotificacion.setText("📋 Comanda #" + p.getIdPedido() + " (" + ubicacion + ") | Estado: " + p.getEstado() + " | Doble clic para ver ticket.");
                    }
                }
            }
        });

        // 6. Doble clic en una comanda para ver el desglose completo de platillos en formato Ticket
        tblComandas.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int fila = tblComandas.getSelectedRow();
                    if (fila >= 0) {
                        Pedido p = pedidoTableModel.getPedidoEn(fila);
                        mostrarDetallesComanda(p);
                    }
                }
            }
        });

        // 7. Iniciar temporizador automático para comunicación con la cocina (cada 10 segundos)
        iniciarTemporizadorCocina();

        // En un panel embebido (CardLayout), detener temporizador al salir
        addHierarchyListener(new HierarchyListener() {
            @Override
            public void hierarchyChanged(HierarchyEvent e) {
                if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                    if (isShowing()) {
                        if (timerRefresco == null || !timerRefresco.isRunning()) {
                            iniciarTemporizadorCocina();
                        }
                    } else {
                        if (timerRefresco != null && timerRefresco.isRunning()) {
                            timerRefresco.stop();
                        }
                    }
                }
            }
        });

    }

    private void optimizarTablaDetalles() {
        tblDetalles.setRowHeight(26);
        tblDetalles.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
        if (tblDetalles.getColumnModel().getColumnCount() >= 5) {
            tblDetalles.getColumnModel().getColumn(0).setPreferredWidth(175); // Producto
            tblDetalles.getColumnModel().getColumn(1).setPreferredWidth(55);  // Cantidad
            tblDetalles.getColumnModel().getColumn(2).setPreferredWidth(85);  // Precio Unit.
            tblDetalles.getColumnModel().getColumn(3).setPreferredWidth(90);  // Subtotal
            tblDetalles.getColumnModel().getColumn(4).setPreferredWidth(120); // Notas
        }
    }

    private void optimizarTablaComandas() {
        tblComandas.setRowHeight(26);
        tblComandas.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
        if (tblComandas.getColumnModel().getColumnCount() >= 7) {
            tblComandas.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
            tblComandas.getColumnModel().getColumn(1).setPreferredWidth(75);  // Tipo
            tblComandas.getColumnModel().getColumn(2).setPreferredWidth(80);  // Mesa
            tblComandas.getColumnModel().getColumn(3).setPreferredWidth(125); // Cliente
            tblComandas.getColumnModel().getColumn(4).setPreferredWidth(110); // Atendido por
            tblComandas.getColumnModel().getColumn(5).setPreferredWidth(85);  // Hora
            tblComandas.getColumnModel().getColumn(6).setPreferredWidth(105); // Estado
        }
    }

    // =========================================================================
    // MÉTODOS DE CARGA DE DATOS (BD -> COMBOBOXES Y TABLAS)
    // =========================================================================

    public void cargarClientes() {
        try {
            List<Cliente> clientes = gestionComandas.listarClientes();
            DefaultComboBoxModel<Cliente> modelo = new DefaultComboBoxModel<>();
            for (Cliente c : clientes) {
                modelo.addElement(c);
            }
            cmbCliente.setModel(modelo);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar clientes: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void cargarMesas() {
        try {
            List<Mesa> mesas = gestionComandas.listarMesasDisponibles();
            DefaultComboBoxModel<Mesa> modelo = new DefaultComboBoxModel<>();
            for (Mesa m : mesas) {
                modelo.addElement(m);
            }
            cmbMesa.setModel(modelo);
            actualizarCapacidadMesa();
            if (mesas.isEmpty() && "Mesa".equals(cmbTipoPedido.getSelectedItem())) {
                lblNotificacion.setText("⚠️ Aviso: No hay mesas libres en salón en este momento.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar mesas: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void cargarProductos() {
        try {
            List<Producto> productos = gestionComandas.listarProductosDisponibles();
            DefaultComboBoxModel<Producto> modelo = new DefaultComboBoxModel<>();
            for (Producto p : productos) {
                modelo.addElement(p);
            }
            cmbProducto.setModel(modelo);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar productos del menú: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void cargarComandas() {
        try {
            List<Pedido> comandas = gestionComandas.listarComandas();
            pedidoTableModel.setPedidos(comandas);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar comandas: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarCapacidadMesa() {
        Mesa m = (Mesa) cmbMesa.getSelectedItem();
        if (m != null && "Mesa".equalsIgnoreCase((String) cmbTipoPedido.getSelectedItem())) {
            lblCapacidadMesa.setText("Capacidad: " + m.getCapacidad() + " personas (Libre)");
        } else {
            lblCapacidadMesa.setText("Capacidad: -");
        }
    }

    /**
     * Monitoreo en segundo plano: consulta pedidos cada 10 segundos y alerta si un plato está listo
     */
    private void iniciarTemporizadorCocina() {
        timerRefresco = new Timer(10000, evt -> {
            try {
                List<Pedido> comandas = gestionComandas.listarComandas();
                for (Pedido p : comandas) {
                    if ("Listo".equalsIgnoreCase(p.getEstado())) {
                        Toolkit.getDefaultToolkit().beep();
                        lblNotificacion.setText("🔔 ¡Mesa " + (p.getNumeroMesa() != null ? p.getNumeroMesa() : "Mostrador") + 
                                " LISTA en cocina! Entregar comanda #" + p.getIdPedido());
                    }
                }
                pedidoTableModel.setPedidos(comandas);
            } catch (SQLException ex) {
                // Silencioso en segundo plano
            }
        });
        timerRefresco.start();
    }

    // =========================================================================
    // LÓGICA DE NEGOCIO Y OPERACIONES DE LA COMANDA
    // =========================================================================

    private void buscarClientePorCedula() {
        String cedula = txtBuscarCedula.getText().trim();
        if (cedula.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor ingrese el número de cédula a buscar.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Cliente encontrado = gestionComandas.buscarClientePorCedula(cedula);
            if (encontrado != null) {
                boolean seleccionado = false;
                for (int i = 0; i < cmbCliente.getItemCount(); i++) {
                    Cliente item = cmbCliente.getItemAt(i);
                    if (item.getIdCliente() == encontrado.getIdCliente()) {
                        cmbCliente.setSelectedIndex(i);
                        seleccionado = true;
                        break;
                    }
                }
                if (!seleccionado) {
                    cargarClientes();
                    for (int i = 0; i < cmbCliente.getItemCount(); i++) {
                        Cliente item = cmbCliente.getItemAt(i);
                        if (item.getIdCliente() == encontrado.getIdCliente()) {
                            cmbCliente.setSelectedIndex(i);
                            seleccionado = true;
                            break;
                        }
                    }
                }
                JOptionPane.showMessageDialog(this, "Cliente encontrado y seleccionado: " + encontrado.getNombre() + " " + encontrado.getApellido(), "Éxito", JOptionPane.INFORMATION_MESSAGE);
            } else {
                int resp = JOptionPane.showConfirmDialog(this, 
                        "No se encontró ningún cliente con la C.I. " + cedula + ".\n¿Desea registrarlo ahora mismo?", 
                        "Cliente No Encontrado", JOptionPane.YES_NO_OPTION);
                if (resp == JOptionPane.YES_OPTION) {
                    registrarClienteRapidoConCedula(cedula);
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al buscar cliente: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void registrarClienteRapidoConCedula(String cedulaSugerida) {
        String cedula = JOptionPane.showInputDialog(this, "Cédula del nuevo cliente:", cedulaSugerida != null ? cedulaSugerida : "");
        if (cedula == null || cedula.trim().isEmpty()) return;

        String nombre = JOptionPane.showInputDialog(this, "Nombre del cliente:");
        if (nombre == null || nombre.trim().isEmpty()) return;

        String apellido = JOptionPane.showInputDialog(this, "Apellido del cliente:");
        if (apellido == null) apellido = "";

        String telefono = JOptionPane.showInputDialog(this, "Teléfono de contacto:");
        if (telefono == null) telefono = "";

        try {
            Cliente nuevo = gestionComandas.registrarClienteRapido(nombre, apellido, cedula, telefono);
            cargarClientes();
            for (int i = 0; i < cmbCliente.getItemCount(); i++) {
                Cliente item = cmbCliente.getItemAt(i);
                if (item.getIdCliente() == nuevo.getIdCliente()) {
                    cmbCliente.setSelectedIndex(i);
                    break;
                }
            }
            JOptionPane.showMessageDialog(this, "Cliente registrado y seleccionado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
        } catch (ReglaNegocioException | SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void seleccionarConsumidorFinal() {
        try {
            Cliente cf = gestionComandas.obtenerConsumidorFinal();
            if (cf != null) {
                for (int i = 0; i < cmbCliente.getItemCount(); i++) {
                    Cliente item = cmbCliente.getItemAt(i);
                    if (item.getIdCliente() == cf.getIdCliente()) {
                        cmbCliente.setSelectedIndex(i);
                        return;
                    }
                }
                cargarClientes();
                cmbCliente.setSelectedItem(cf);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al obtener Consumidor Final: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void agregarPlatillo() {
        Producto producto = (Producto) cmbProducto.getSelectedItem();
        if (producto == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un platillo o bebida del menú.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int cantidad = (Integer) spnCantidad.getValue();
        if (cantidad <= 0) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser de al menos 1 unidad.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String notas = txtNotas.getText().trim();

        DetallePedido detalle = new DetallePedido();
        detalle.setIdProducto(producto.getIdProducto());
        detalle.setNombreProducto(producto.getNombre());
        detalle.setCantidad(cantidad);
        detalle.setPrecioUnitarioUsd(producto.getPrecioUsd());
        detalle.setNotas(notas);

        detalleTableModel.agregarDetalle(detalle);
        actualizarTotal();

        // Limpiar controles para el siguiente platillo de forma ágil
        spnCantidad.setValue(1);
        txtNotas.setText("");
        cmbProducto.requestFocus();
    }

    private void quitarPlatillo() {
        int fila = tblDetalles.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un platillo de la lista para quitarlo.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }
        detalleTableModel.eliminarDetalle(fila);
        actualizarTotal();
    }

    private void vaciarCarrito() {
        if (detalleTableModel.getRowCount() > 0) {
            int resp = JOptionPane.showConfirmDialog(this, "¿Está seguro de vaciar todos los platillos de la comanda actual?", "Vaciar Carrito", JOptionPane.YES_NO_OPTION);
            if (resp == JOptionPane.YES_OPTION) {
                detalleTableModel.limpiar();
                actualizarTotal();
            }
        }
    }

    private void actualizarTotal() {
        BigDecimal total = detalleTableModel.calcularTotal();
        lblTotalMonto.setText(String.format("$ %.2f", total));
        lblCantItems.setText("Items: " + detalleTableModel.getCantidadTotalItems());
    }

    private void registrarComanda() {
        try {
            Cliente cliente = (Cliente) cmbCliente.getSelectedItem();
            if (cliente == null) {
                JOptionPane.showMessageDialog(this, "Debe seleccionar un cliente para la comanda.", "Atención", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (detalleTableModel.getDetalles().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Debe agregar al menos un platillo a la comanda antes de registrar.", "Atención", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String tipoPedido = (String) cmbTipoPedido.getSelectedItem();
            Integer idMesa = null;

            if ("Mesa".equalsIgnoreCase(tipoPedido)) {
                Mesa mesa = (Mesa) cmbMesa.getSelectedItem();
                if (mesa == null) {
                    JOptionPane.showMessageDialog(this, "Debe seleccionar una mesa disponible.", "Atención", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                idMesa = mesa.getIdMesa();
            }

            // Armar objeto Pedido
            Pedido pedido = new Pedido();
            pedido.setIdEmpleado(usuarioActual.getIdEmpleado());
            pedido.setIdCliente(cliente.getIdCliente());
            pedido.setIdMesa(idMesa);
            pedido.setTipoPedido(tipoPedido);
            pedido.setEstado("Pendiente");
            pedido.setDetalles(detalleTableModel.getDetalles());

            // Ejecución transaccional mediante el servicio
            int idGenerado = gestionComandas.registrarComanda(pedido);

            Toolkit.getDefaultToolkit().beep();
            JOptionPane.showMessageDialog(this, 
                    "¡Comanda #" + idGenerado + " registrada con éxito!\nEnviada a Cocina como: 'Pendiente'.", 
                    "Comanda Creada", JOptionPane.INFORMATION_MESSAGE);

            limpiarFormularioComanda();
            cargarMesas();
            cargarComandas();

        } catch (ReglaNegocioException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Regla de Negocio", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error SQL al procesar comanda: " + e.getMessage(), "Error en Base de Datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void avanzarEstadoComanda() {
        int fila = tblComandas.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una comanda de la tabla para cambiar su estado.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Pedido pedido = pedidoTableModel.getPedidoEn(fila);
        if (pedido == null) return;

        String estadoActual = pedido.getEstado();
        String nuevoEstado;

        if ("Pendiente".equalsIgnoreCase(estadoActual)) {
            nuevoEstado = "En Preparación";
        } else if ("En Preparación".equalsIgnoreCase(estadoActual)) {
            nuevoEstado = "Listo";
        } else if ("Listo".equalsIgnoreCase(estadoActual)) {
            nuevoEstado = "Entregado";
        } else if ("Entregado".equalsIgnoreCase(estadoActual)) {
            JOptionPane.showMessageDialog(this, "Esta comanda ya ha sido entregada a la mesa.", "Información", JOptionPane.INFORMATION_MESSAGE);
            return;
        } else if ("Cancelado".equalsIgnoreCase(estadoActual)) {
            JOptionPane.showMessageDialog(this, "Una comanda cancelada no puede cambiar de estado.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        } else {
            nuevoEstado = "En Preparación";
        }

        int resp = JOptionPane.showConfirmDialog(this, 
                "¿Desea cambiar la Comanda #" + pedido.getIdPedido() + "\nde '" + estadoActual + "' ➔ '" + nuevoEstado + "'?", 
                "Avanzar Estado", JOptionPane.YES_NO_OPTION);

        if (resp == JOptionPane.YES_OPTION) {
            try {
                gestionComandas.cambiarEstadoComanda(pedido.getIdPedido(), nuevoEstado);
                JOptionPane.showMessageDialog(this, "Comanda #" + pedido.getIdPedido() + " actualizada a: " + nuevoEstado, "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarComandas();
                cargarMesas();
            } catch (ReglaNegocioException | SQLException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void cancelarComanda() {
        int fila = tblComandas.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione la comanda que desea cancelar.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Pedido pedido = pedidoTableModel.getPedidoEn(fila);
        if (pedido == null) return;

        int resp = JOptionPane.showConfirmDialog(this, 
                "¿Está seguro de CANCELAR la Comanda #" + pedido.getIdPedido() + "?\nEsta acción no se puede deshacer.", 
                "Confirmar Cancelación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (resp == JOptionPane.YES_OPTION) {
            try {
                gestionComandas.cancelarComanda(pedido.getIdPedido(), usuarioActual);
                JOptionPane.showMessageDialog(this, "Comanda #" + pedido.getIdPedido() + " cancelada correctamente.", "Cancelada", JOptionPane.INFORMATION_MESSAGE);
                cargarComandas();
                cargarMesas();
            } catch (ReglaNegocioException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Cancelación Denegada", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error al cancelar comanda: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiarFormularioComanda() {
        detalleTableModel.limpiar();
        actualizarTotal();
        txtBuscarCedula.setText("");
        txtNotas.setText("");
        spnCantidad.setValue(1);
        seleccionarConsumidorFinal();
    }

    private void mostrarDetallesComanda(Pedido pedido) {
        if (pedido == null) return;
        try {
            List<DetallePedido> detalles = gestionComandas.obtenerDetallesComanda(pedido.getIdPedido());
            if (detalles.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                        "La comanda #" + pedido.getIdPedido() + " no tiene platillos registrados.", 
                        "Detalles de Comanda", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("=========================================================\n");
            sb.append("   COMANDA #").append(pedido.getIdPedido()).append(" - DETALLES DEL PEDIDO\n");
            sb.append("=========================================================\n");
            sb.append("Tipo: ").append(pedido.getTipoPedido());
            if (pedido.getNumeroMesa() != null && pedido.getNumeroMesa() > 0) {
                sb.append("  |  Mesa: ").append(pedido.getNumeroMesa());
            }
            sb.append("  |  Estado: ").append(pedido.getEstado()).append("\n");
            sb.append("Cliente: ").append(pedido.getNombreCliente() != null ? pedido.getNombreCliente() : "N/A").append("\n");
            sb.append("Atendido por: ").append(pedido.getNombreEmpleado() != null ? pedido.getNombreEmpleado() : "N/A").append("\n");
            sb.append("---------------------------------------------------------\n");
            sb.append(String.format("%-22s %-6s %-12s %-12s\n", "Platillo", "Cant.", "P.Unit ($)", "Subtotal ($)"));
            sb.append("---------------------------------------------------------\n");

            BigDecimal total = BigDecimal.ZERO;
            for (DetallePedido d : detalles) {
                sb.append(String.format("%-22s %-6d $ %-10.2f $ %-10.2f\n", 
                        d.getNombreProducto(), d.getCantidad(), d.getPrecioUnitarioUsd(), d.getSubtotalUsd()));
                if (d.getNotas() != null && !d.getNotas().trim().isEmpty()) {
                    sb.append("   -> Nota: ").append(d.getNotas().trim()).append("\n");
                }
                total = total.add(d.getSubtotalUsd());
            }
            sb.append("---------------------------------------------------------\n");
            sb.append(String.format("TOTAL ESTIMADO: $ %.2f\n", total));
            sb.append("=========================================================");

            javax.swing.JTextArea txtArea = new javax.swing.JTextArea(sb.toString());
            txtArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));
            txtArea.setEditable(false);
            javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(txtArea);
            scroll.setPreferredSize(new java.awt.Dimension(500, 300));

            JOptionPane.showMessageDialog(this, scroll, "Detalle de Comanda #" + pedido.getIdPedido(), JOptionPane.PLAIN_MESSAGE);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar los platillos de la comanda: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }



    /**
     * Ajusta el panel al área visible sin regenerar el .form de NetBeans.
     * Solo se configuran medidas preferidas/mínimas.
     */
    private void dimensionarPanelAdaptable() {
        Dimension areaPadre = (getParent() != null && getParent().getWidth() > 0)
                ? getParent().getSize()
                : Toolkit.getDefaultToolkit().getScreenSize();
        int anchoSeguro = Math.max(960, Math.min(1120, areaPadre.width - 40));
        int altoSeguro = Math.max(600, Math.min(665, areaPadre.height - 80));
        setPreferredSize(new Dimension(anchoSeguro, altoSeguro));
        setMinimumSize(new Dimension(900, 560));
        tblDetalles.setPreferredSize(new Dimension(Math.max(460, anchoSeguro / 2 - 50), Math.max(220, altoSeguro / 2 - 140)));
        tblComandas.setPreferredSize(new Dimension(Math.max(420, anchoSeguro / 2 - 60), Math.max(280, altoSeguro / 2 - 80)));
        revalidate();
        repaint();
    }

    // Método pensado para el Dashboard al mostrar la tarjeta
    public void recargarComandas() {
        cargarClientes();
        cargarMesas();
        cargarProductos();
        cargarComandas();
        seleccionarConsumidorFinal();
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
        lblMeseroEnTurno = new javax.swing.JLabel();
        lblTimerInfo = new javax.swing.JLabel();
        pnlClienteMesa = new javax.swing.JPanel();
        lblCedula = new javax.swing.JLabel();
        txtBuscarCedula = new javax.swing.JTextField();
        btnBuscarCliente = new javax.swing.JButton();
        lblCliente = new javax.swing.JLabel();
        cmbCliente = new javax.swing.JComboBox<>();
        btnNuevoCliente = new javax.swing.JButton();
        btnConsumidorFinal = new javax.swing.JButton();
        lblTipoPedido = new javax.swing.JLabel();
        cmbTipoPedido = new javax.swing.JComboBox<>();
        lblMesa = new javax.swing.JLabel();
        cmbMesa = new javax.swing.JComboBox<>();
        lblCapacidadMesa = new javax.swing.JLabel();
        btnReporteComandas = new javax.swing.JButton();
        btnMonitorCocina1 = new javax.swing.JButton();
        pnlDetalles = new javax.swing.JPanel();
        lblProducto = new javax.swing.JLabel();
        cmbProducto = new javax.swing.JComboBox<>();
        lblCantidad = new javax.swing.JLabel();
        spnCantidad = new javax.swing.JSpinner();
        lblNotas = new javax.swing.JLabel();
        txtNotas = new javax.swing.JTextField();
        btnAgregarPlatillo = new javax.swing.JButton();
        jScrollPaneDetalles = new javax.swing.JScrollPane();
        tblDetalles = new javax.swing.JTable();
        btnQuitarPlatillo = new javax.swing.JButton();
        btnLimpiarCarrito = new javax.swing.JButton();
        lblCantItems = new javax.swing.JLabel();
        lblTotalTexto = new javax.swing.JLabel();
        lblTotalMonto = new javax.swing.JLabel();
        btnRegistrarComanda = new javax.swing.JButton();
        pnlHistorial = new javax.swing.JPanel();
        btnRefrescar = new javax.swing.JButton();
        btnAvanzarEstado = new javax.swing.JButton();
        btnCancelarComanda = new javax.swing.JButton();
        jScrollPaneComandas = new javax.swing.JScrollPane();
        tblComandas = new javax.swing.JTable();
        lblLeyenda = new javax.swing.JLabel();
        lblNotificacion = new javax.swing.JLabel();

        pnlHeader.setBackground(new java.awt.Color(27, 56, 134));
        pnlHeader.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTitulo.setFont(new java.awt.Font("SansSerif", 1, 22)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setText("VEGALIA");
        pnlHeader.add(lblTitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 10, 110, 32));

        lblSubtitulo.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        lblSubtitulo.setForeground(new java.awt.Color(168, 196, 240));
        lblSubtitulo.setText("|  SISTEMA DE GESTIÓN DE COMANDAS & RESTAURANTE");
        pnlHeader.add(lblSubtitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 14, 380, 26));

        lblMeseroEnTurno.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        lblMeseroEnTurno.setForeground(new java.awt.Color(255, 255, 255));
        lblMeseroEnTurno.setText("👤 Usuario: Sistema");
        pnlHeader.add(lblMeseroEnTurno, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 20, 150, 28));

        lblTimerInfo.setFont(new java.awt.Font("SansSerif", 2, 11)); // NOI18N
        lblTimerInfo.setForeground(new java.awt.Color(208, 226, 255));
        lblTimerInfo.setText("🔔 Cocina en línea (10s) | 🟢 Activo");
        pnlHeader.add(lblTimerInfo, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 20, 230, 28));

        pnlClienteMesa.setBackground(new java.awt.Color(255, 255, 255));
        pnlClienteMesa.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "1. Información del Servicio (Cliente y Mesa)", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("SansSerif", 1, 12), new java.awt.Color(27, 56, 134))); // NOI18N
        pnlClienteMesa.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblCedula.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        lblCedula.setText("Cédula / C.I.:");
        pnlClienteMesa.add(lblCedula, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 100, 30));

        txtBuscarCedula.setFont(new java.awt.Font("SansSerif", 0, 12)); // NOI18N
        txtBuscarCedula.addActionListener(this::txtBuscarCedulaActionPerformed);
        pnlClienteMesa.add(txtBuscarCedula, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 20, 115, 26));

        btnBuscarCliente.setBackground(new java.awt.Color(27, 56, 134));
        btnBuscarCliente.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        btnBuscarCliente.setForeground(new java.awt.Color(255, 255, 255));
        btnBuscarCliente.setText("🔍 Buscar");
        btnBuscarCliente.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnBuscarCliente.addActionListener(this::btnBuscarClienteActionPerformed);
        pnlClienteMesa.add(btnBuscarCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 20, 110, 26));

        lblCliente.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        lblCliente.setText("Cliente:");
        pnlClienteMesa.add(lblCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 20, 70, 26));

        cmbCliente.setFont(new java.awt.Font("SansSerif", 0, 12)); // NOI18N
        cmbCliente.addActionListener(this::cmbClienteActionPerformed);
        pnlClienteMesa.add(cmbCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 20, 250, 26));

        btnNuevoCliente.setBackground(new java.awt.Color(44, 108, 217));
        btnNuevoCliente.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        btnNuevoCliente.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevoCliente.setText("+ Nuevo");
        btnNuevoCliente.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnNuevoCliente.addActionListener(this::btnNuevoClienteActionPerformed);
        pnlClienteMesa.add(btnNuevoCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(720, 20, 100, 26));

        btnConsumidorFinal.setBackground(new java.awt.Color(230, 238, 248));
        btnConsumidorFinal.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        btnConsumidorFinal.setForeground(new java.awt.Color(27, 56, 134));
        btnConsumidorFinal.setText("cliente rapido ");
        btnConsumidorFinal.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnConsumidorFinal.addActionListener(this::btnConsumidorFinalActionPerformed);
        pnlClienteMesa.add(btnConsumidorFinal, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 20, 140, 26));

        lblTipoPedido.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        lblTipoPedido.setText("Modalidad:");
        pnlClienteMesa.add(lblTipoPedido, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 62, 85, 26));

        cmbTipoPedido.setFont(new java.awt.Font("SansSerif", 0, 12)); // NOI18N
        cmbTipoPedido.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Mesa", "Para Llevar", "Delivery" }));
        cmbTipoPedido.addActionListener(this::cmbTipoPedidoActionPerformed);
        pnlClienteMesa.add(cmbTipoPedido, new org.netbeans.lib.awtextra.AbsoluteConstraints(105, 62, 115, 26));

        lblMesa.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        lblMesa.setText("Mesa en Salón:");
        pnlClienteMesa.add(lblMesa, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 60, 120, 26));

        cmbMesa.setFont(new java.awt.Font("SansSerif", 0, 12)); // NOI18N
        cmbMesa.addActionListener(this::cmbMesaActionPerformed);
        pnlClienteMesa.add(cmbMesa, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 60, 180, 26));

        lblCapacidadMesa.setFont(new java.awt.Font("SansSerif", 2, 12)); // NOI18N
        lblCapacidadMesa.setForeground(new java.awt.Color(102, 102, 102));
        lblCapacidadMesa.setText("Capacidad: -");
        pnlClienteMesa.add(lblCapacidadMesa, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 60, 100, 26));

        btnReporteComandas.setText("Reporte Comandas");
        btnReporteComandas.addActionListener(this::btnReporteComandasActionPerformed);
        pnlClienteMesa.add(btnReporteComandas, new org.netbeans.lib.awtextra.AbsoluteConstraints(880, 60, 160, 40));

        btnMonitorCocina1.setText("Monitor Cocina");
        btnMonitorCocina1.addActionListener(this::btnMonitorCocina1ActionPerformed);
        pnlClienteMesa.add(btnMonitorCocina1, new org.netbeans.lib.awtextra.AbsoluteConstraints(720, 60, 140, 40));

        pnlDetalles.setBackground(new java.awt.Color(255, 255, 255));
        pnlDetalles.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "2. Platillos de la Comanda (Pedido en Curso)", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("SansSerif", 1, 12), new java.awt.Color(27, 56, 134))); // NOI18N
        pnlDetalles.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblProducto.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        lblProducto.setText("Platillo / Bebida:");
        pnlDetalles.add(lblProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 24, 100, 26));

        cmbProducto.setFont(new java.awt.Font("SansSerif", 0, 12)); // NOI18N
        pnlDetalles.add(cmbProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 24, 295, 26));

        lblCantidad.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        lblCantidad.setText("Cant:");
        pnlDetalles.add(lblCantidad, new org.netbeans.lib.awtextra.AbsoluteConstraints(425, 24, 35, 26));

        spnCantidad.setFont(new java.awt.Font("SansSerif", 0, 12)); // NOI18N
        spnCantidad.setModel(new javax.swing.SpinnerNumberModel(1, 1, null, 1));
        pnlDetalles.add(spnCantidad, new org.netbeans.lib.awtextra.AbsoluteConstraints(465, 24, 70, 26));

        lblNotas.setFont(new java.awt.Font("SansSerif", 0, 11)); // NOI18N
        lblNotas.setForeground(new java.awt.Color(102, 102, 102));
        lblNotas.setText("Instrucciones de la comanda  (Ej: sin/cebolla, sin/salsa):");
        pnlDetalles.add(lblNotas, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 55, 350, 20));

        txtNotas.setFont(new java.awt.Font("SansSerif", 0, 12)); // NOI18N
        pnlDetalles.add(txtNotas, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 78, 380, 26));

        btnAgregarPlatillo.setBackground(new java.awt.Color(44, 108, 217));
        btnAgregarPlatillo.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        btnAgregarPlatillo.setForeground(new java.awt.Color(255, 255, 255));
        btnAgregarPlatillo.setText("➕ Agregar");
        btnAgregarPlatillo.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnAgregarPlatillo.addActionListener(this::btnAgregarPlatilloActionPerformed);
        pnlDetalles.add(btnAgregarPlatillo, new org.netbeans.lib.awtextra.AbsoluteConstraints(405, 78, 130, 26));

        tblDetalles.setFont(new java.awt.Font("SansSerif", 0, 12)); // NOI18N
        tblDetalles.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Producto", "Cantidad", "Precio Unit. ($)", "Subtotal ($)", "Notas"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPaneDetalles.setViewportView(tblDetalles);

        pnlDetalles.add(jScrollPaneDetalles, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 112, 520, 248));

        btnQuitarPlatillo.setBackground(new java.awt.Color(255, 240, 240));
        btnQuitarPlatillo.setFont(new java.awt.Font("SansSerif", 1, 11)); // NOI18N
        btnQuitarPlatillo.setForeground(new java.awt.Color(198, 40, 40));
        btnQuitarPlatillo.setText("✕ Quitar Item");
        btnQuitarPlatillo.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnQuitarPlatillo.addActionListener(this::btnQuitarPlatilloActionPerformed);
        pnlDetalles.add(btnQuitarPlatillo, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 370, 115, 30));

        btnLimpiarCarrito.setBackground(new java.awt.Color(245, 247, 250));
        btnLimpiarCarrito.setFont(new java.awt.Font("SansSerif", 0, 11)); // NOI18N
        btnLimpiarCarrito.setForeground(new java.awt.Color(102, 102, 102));
        btnLimpiarCarrito.setText("🧹 Vaciar Todo");
        btnLimpiarCarrito.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnLimpiarCarrito.addActionListener(this::btnLimpiarCarritoActionPerformed);
        pnlDetalles.add(btnLimpiarCarrito, new org.netbeans.lib.awtextra.AbsoluteConstraints(135, 370, 115, 30));

        lblCantItems.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        lblCantItems.setForeground(new java.awt.Color(27, 56, 134));
        lblCantItems.setText("Items: 0");
        pnlDetalles.add(lblCantItems, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 370, 80, 30));

        lblTotalTexto.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        lblTotalTexto.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblTotalTexto.setText("TOTAL:");
        pnlDetalles.add(lblTotalTexto, new org.netbeans.lib.awtextra.AbsoluteConstraints(345, 370, 60, 30));

        lblTotalMonto.setFont(new java.awt.Font("SansSerif", 1, 22)); // NOI18N
        lblTotalMonto.setForeground(new java.awt.Color(27, 56, 134));
        lblTotalMonto.setText("$ 0.00");
        pnlDetalles.add(lblTotalMonto, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 370, 125, 30));

        btnRegistrarComanda.setBackground(new java.awt.Color(27, 56, 134));
        btnRegistrarComanda.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        btnRegistrarComanda.setForeground(new java.awt.Color(255, 255, 255));
        btnRegistrarComanda.setText("✔ REGISTRAR COMANDA (ENVIAR A COCINA)");
        btnRegistrarComanda.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnRegistrarComanda.addActionListener(this::btnRegistrarComandaActionPerformed);
        pnlDetalles.add(btnRegistrarComanda, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 420, 520, 46));

        pnlHistorial.setBackground(new java.awt.Color(255, 255, 255));
        pnlHistorial.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "3. Monitor de Comandas Activas en Salón y Cocina", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("SansSerif", 1, 12), new java.awt.Color(27, 56, 134))); // NOI18N
        pnlHistorial.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnRefrescar.setBackground(new java.awt.Color(240, 244, 250));
        btnRefrescar.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        btnRefrescar.setForeground(new java.awt.Color(27, 56, 134));
        btnRefrescar.setText("🔄 Refrescar");
        btnRefrescar.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnRefrescar.addActionListener(this::btnRefrescarActionPerformed);
        pnlHistorial.add(btnRefrescar, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 24, 115, 30));

        btnAvanzarEstado.setBackground(new java.awt.Color(44, 108, 217));
        btnAvanzarEstado.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        btnAvanzarEstado.setForeground(new java.awt.Color(255, 255, 255));
        btnAvanzarEstado.setText("⏩ siguiente fase");
        btnAvanzarEstado.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnAvanzarEstado.addActionListener(this::btnAvanzarEstadoActionPerformed);
        pnlHistorial.add(btnAvanzarEstado, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 24, 170, 30));

        btnCancelarComanda.setBackground(new java.awt.Color(211, 47, 47));
        btnCancelarComanda.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        btnCancelarComanda.setForeground(new java.awt.Color(255, 255, 255));
        btnCancelarComanda.setText("🚫 Cancelar Comanda");
        btnCancelarComanda.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnCancelarComanda.addActionListener(this::btnCancelarComandaActionPerformed);
        pnlHistorial.add(btnCancelarComanda, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 24, 180, 30));

        tblComandas.setFont(new java.awt.Font("SansSerif", 0, 12)); // NOI18N
        tblComandas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Tipo", "Mesa", "Cliente", "Atendido por", "Hora", "Estado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPaneComandas.setViewportView(tblComandas);

        pnlHistorial.add(jScrollPaneComandas, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 500, 335));

        lblLeyenda.setFont(new java.awt.Font("SansSerif", 2, 11)); // NOI18N
        lblLeyenda.setForeground(new java.awt.Color(102, 102, 102));
        lblLeyenda.setText("Ciclo: 🟡 Pendiente ➔ 🔵 En Cocina ➔ 🟢 ¡Listo! ➔ ⚪ Entregado");
        pnlHistorial.add(lblLeyenda, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 410, 505, 20));

        lblNotificacion.setFont(new java.awt.Font("SansSerif", 0, 11)); // NOI18N
        lblNotificacion.setForeground(new java.awt.Color(27, 56, 134));
        lblNotificacion.setText("💡 Haz clic en una comanda para ver detalles o doble clic para ver el ticket completo.");
        pnlHistorial.add(lblNotificacion, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 435, 505, 24));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(pnlDetalles, javax.swing.GroupLayout.PREFERRED_SIZE, 550, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlHistorial, javax.swing.GroupLayout.PREFERRED_SIZE, 520, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addComponent(pnlClienteMesa, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlHeader, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlClienteMesa, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(pnlDetalles, javax.swing.GroupLayout.PREFERRED_SIZE, 490, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pnlHistorial, javax.swing.GroupLayout.PREFERRED_SIZE, 490, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnBuscarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarClienteActionPerformed
        buscarClientePorCedula();
    }//GEN-LAST:event_btnBuscarClienteActionPerformed

    private void cmbClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbClienteActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbClienteActionPerformed

    private void btnNuevoClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoClienteActionPerformed
        registrarClienteRapidoConCedula(null);
    }//GEN-LAST:event_btnNuevoClienteActionPerformed

    private void btnConsumidorFinalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConsumidorFinalActionPerformed
        seleccionarConsumidorFinal();
    }//GEN-LAST:event_btnConsumidorFinalActionPerformed

    private void cmbTipoPedidoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTipoPedidoActionPerformed
        String seleccionado = (String) cmbTipoPedido.getSelectedItem();
        boolean esMesa = "Mesa".equalsIgnoreCase(seleccionado);
        cmbMesa.setEnabled(esMesa);
        lblMesa.setEnabled(esMesa);
        lblCapacidadMesa.setEnabled(esMesa);
        if (!esMesa) {
            cmbMesa.setSelectedItem(null);
            lblCapacidadMesa.setText("Modalidad: Sin mesa asignada");
        } else {
            actualizarCapacidadMesa();
        }
    }//GEN-LAST:event_cmbTipoPedidoActionPerformed

    private void cmbMesaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbMesaActionPerformed
        actualizarCapacidadMesa();
    }//GEN-LAST:event_cmbMesaActionPerformed

    private void btnAgregarPlatilloActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarPlatilloActionPerformed
        agregarPlatillo();
    }//GEN-LAST:event_btnAgregarPlatilloActionPerformed

    private void btnQuitarPlatilloActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuitarPlatilloActionPerformed
        quitarPlatillo();
    }//GEN-LAST:event_btnQuitarPlatilloActionPerformed

    private void btnLimpiarCarritoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarCarritoActionPerformed
        vaciarCarrito();
    }//GEN-LAST:event_btnLimpiarCarritoActionPerformed

    private void btnRegistrarComandaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarComandaActionPerformed
        registrarComanda();
    }//GEN-LAST:event_btnRegistrarComandaActionPerformed

    private void btnRefrescarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefrescarActionPerformed
        cargarComandas();
        cargarMesas();
        lblNotificacion.setText("✅ Comandas y mesas sincronizadas con la base de datos.");
    }//GEN-LAST:event_btnRefrescarActionPerformed

    private void btnAvanzarEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAvanzarEstadoActionPerformed
        avanzarEstadoComanda();
    }//GEN-LAST:event_btnAvanzarEstadoActionPerformed

    private void btnCancelarComandaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarComandaActionPerformed
        cancelarComanda();
    }//GEN-LAST:event_btnCancelarComandaActionPerformed

    private void btnReporteComandasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReporteComandasActionPerformed
        java.awt.Frame padre = javax.swing.JOptionPane.getFrameForComponent(this);
        com.mycompany.vlag.vista.reportes.FrmFiltroReporteComandas dialog = new com.mycompany.vlag.vista.reportes.FrmFiltroReporteComandas(padre, true);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }//GEN-LAST:event_btnReporteComandasActionPerformed

    private void txtBuscarCedulaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarCedulaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBuscarCedulaActionPerformed

    private void btnMonitorCocina1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMonitorCocina1ActionPerformed
        if (cocinaFrame == null || !cocinaFrame.isDisplayable()) {
            cocinaFrame = new CocinaFrame();
            cocinaFrame.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent e) {
                    cocinaFrame = null;
                }
            });
        }
        cocinaFrame.setLocationRelativeTo(this);
        cocinaFrame.toFront();
        cocinaFrame.setVisible(true);
    }//GEN-LAST:event_btnMonitorCocina1ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAgregarPlatillo;
    private javax.swing.JButton btnAvanzarEstado;
    private javax.swing.JButton btnBuscarCliente;
    private javax.swing.JButton btnCancelarComanda;
    private javax.swing.JButton btnConsumidorFinal;
    private javax.swing.JButton btnLimpiarCarrito;
    private javax.swing.JButton btnMonitorCocina1;
    private javax.swing.JButton btnNuevoCliente;
    private javax.swing.JButton btnQuitarPlatillo;
    private javax.swing.JButton btnRefrescar;
    private javax.swing.JButton btnRegistrarComanda;
    private javax.swing.JButton btnReporteComandas;
    private javax.swing.JComboBox<com.mycompany.vlag.modelo.Cliente> cmbCliente;
    private javax.swing.JComboBox<com.mycompany.vlag.modelo.Mesa> cmbMesa;
    private javax.swing.JComboBox<com.mycompany.vlag.modelo.Producto> cmbProducto;
    private javax.swing.JComboBox<String> cmbTipoPedido;
    private javax.swing.JScrollPane jScrollPaneComandas;
    private javax.swing.JScrollPane jScrollPaneDetalles;
    private javax.swing.JLabel lblCantItems;
    private javax.swing.JLabel lblCantidad;
    private javax.swing.JLabel lblCapacidadMesa;
    private javax.swing.JLabel lblCedula;
    private javax.swing.JLabel lblCliente;
    private javax.swing.JLabel lblLeyenda;
    private javax.swing.JLabel lblMesa;
    private javax.swing.JLabel lblMeseroEnTurno;
    private javax.swing.JLabel lblNotas;
    private javax.swing.JLabel lblNotificacion;
    private javax.swing.JLabel lblProducto;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTimerInfo;
    private javax.swing.JLabel lblTipoPedido;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTotalMonto;
    private javax.swing.JLabel lblTotalTexto;
    private javax.swing.JPanel pnlClienteMesa;
    private javax.swing.JPanel pnlDetalles;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlHistorial;
    private javax.swing.JSpinner spnCantidad;
    private javax.swing.JTable tblComandas;
    private javax.swing.JTable tblDetalles;
    private javax.swing.JTextField txtBuscarCedula;
    private javax.swing.JTextField txtNotas;
    // End of variables declaration//GEN-END:variables
}
