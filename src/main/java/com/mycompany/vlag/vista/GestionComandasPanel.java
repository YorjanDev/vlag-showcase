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
import java.awt.Color;
import javax.swing.JScrollPane;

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
        jScrollPaneDetalles.getViewport().setBackground(java.awt.Color.WHITE);
        tblDetalles.setFillsViewportHeight(true);
        jScrollPaneComandas.getViewport().setBackground(java.awt.Color.WHITE);
        tblComandas.setFillsViewportHeight(true);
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
public void aplicarPermisosComandas(String rolUsuario) {
    if (rolUsuario == null) return;
    String rolLimpio = rolUsuario.trim().toLowerCase();

    if (rolLimpio.equals("Cocina") || rolLimpio.equals("cocina"))  {
        pnlClienteMesa.setVisible(false);
        pnlDetalles.setVisible(false); 
        
    } else if (rolLimpio.equals("mesero") || rolLimpio.equals("empleado")) {
        btnAvanzarEstado.setEnabled(false);   
        btnCancelarComanda.setEnabled(false);
        btnAvanzarEstado.setToolTipText("No tienes permisos para modificar el estado de las comandas.");
        btnCancelarComanda.setToolTipText("Acción restringida para meseros.");
        
    } else if (rolLimpio.equals("Administrador") || rolLimpio.equals("Admin")) {
        pnlDetalles.setVisible(true);
        btnAvanzarEstado.setEnabled(true);
        btnCancelarComanda.setEnabled(true);
    }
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
            if (m.tieneMesasUnidas()) {
                lblCapacidadMesa.setText("Capacidad: " + m.getCapacidadTotal() + " personas (" + m.getDetalleUniones() + ")");
            } else {
                lblCapacidadMesa.setText("Capacidad: " + m.getCapacidad() + " personas (Libre)");
            }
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
        String cedula = JOptionPane.showInputDialog(this, "Cédula / C.I. del cliente:", cedulaSugerida != null ? cedulaSugerida : "");
        if (cedula == null || cedula.trim().isEmpty()) return;

        String nombreCompleto = JOptionPane.showInputDialog(this, "Nombre y Apellido del cliente:");
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) return;

        String nombre = nombreCompleto.trim();
        String apellido = "";
        int idx = nombre.indexOf(" ");
        if (idx > 0) {
            apellido = nombre.substring(idx + 1).trim();
            nombre = nombre.substring(0, idx).trim();
        }
        if (nombre.length() > 15) nombre = nombre.substring(0, 15);
        if (apellido.length() > 15) apellido = apellido.substring(0, 15);

        try {
            Cliente nuevo = new Cliente();
            nuevo.setCedula(cedula.trim());
            nuevo.setNombre(nombre);
            nuevo.setApellido(apellido);
            nuevo.setTelefono("");
            nuevo.setDireccion("Local");
            gestionComandas.guardarCliente(nuevo);

            cargarClientes();
            for (int i = 0; i < cmbCliente.getItemCount(); i++) {
                Cliente item = cmbCliente.getItemAt(i);
                if (item.getIdCliente() == nuevo.getIdCliente()) {
                    cmbCliente.setSelectedIndex(i);
                    break;
                }
            }
            JOptionPane.showMessageDialog(this, "Cliente registrado y seleccionado en la comanda.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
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
            JOptionPane.showMessageDialog(this, "Error al obtener Cliente Rápido: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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
        java.awt.GridBagConstraints gridBagConstraints;

        pnlHeader = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        lblMeseroEnTurno = new javax.swing.JLabel();
        btnReporteComandas = new javax.swing.JButton();
        pnlClienteMesa = new javax.swing.JPanel();
        lblCedula = new javax.swing.JLabel();
        txtBuscarCedula = new javax.swing.JTextField();
        btnBuscarCliente = new javax.swing.JButton();
        lblCliente = new javax.swing.JLabel();
        cmbCliente = new javax.swing.JComboBox<>();
        btnNuevoCliente = new javax.swing.JButton();
        btnModificarCliente = new javax.swing.JButton();
        btnConsumidorFinal = new javax.swing.JButton();
        lblTipoPedido = new javax.swing.JLabel();
        cmbTipoPedido = new javax.swing.JComboBox<>();
        lblMesa = new javax.swing.JLabel();
        btnGestionMesas = new javax.swing.JButton();
        cmbMesa = new javax.swing.JComboBox<>();
        lblCapacidadMesa = new javax.swing.JLabel();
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
        btnAvanzarEstado = new javax.swing.JButton();
        jScrollPaneComandas = new javax.swing.JScrollPane();
        tblComandas = new javax.swing.JTable();
        lblLeyenda = new javax.swing.JLabel();
        lblNotificacion = new javax.swing.JLabel();
        btnRefrescar = new javax.swing.JButton();
        btnCancelarComanda = new javax.swing.JButton();

        setBackground(new java.awt.Color(255, 255, 255));
        setLayout(new java.awt.GridBagLayout());

        pnlHeader.setBackground(new java.awt.Color(27, 56, 134));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitulo.setText("VLAG");

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblSubtitulo.setForeground(new java.awt.Color(168, 196, 240));
        lblSubtitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblSubtitulo.setText("Gestión de Comandas");

        lblMeseroEnTurno.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        lblMeseroEnTurno.setForeground(new java.awt.Color(255, 255, 255));
        lblMeseroEnTurno.setText("👤 Usuario: Sistema");

        btnReporteComandas.setBackground(new java.awt.Color(230, 238, 248));
        btnReporteComandas.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnReporteComandas.setForeground(new java.awt.Color(27, 56, 134));
        btnReporteComandas.setText("Reporte Comandas");
        btnReporteComandas.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnReporteComandas.addActionListener(this::btnReporteComandasActionPerformed);

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(56, 56, 56)
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblSubtitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 380, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblMeseroEnTurno, javax.swing.GroupLayout.DEFAULT_SIZE, 723, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnReporteComandas, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(107, 107, 107))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblSubtitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblMeseroEnTurno, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 6, Short.MAX_VALUE))
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnReporteComandas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = 412;
        gridBagConstraints.ipady = 6;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(6, 0, 0, 0);
        add(pnlHeader, gridBagConstraints);

        pnlClienteMesa.setBackground(new java.awt.Color(255, 255, 255));
        pnlClienteMesa.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(205, 224, 242), 3), "Información del Cliente", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(27, 56, 134))); // NOI18N

        lblCedula.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblCedula.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblCedula.setText("Cédula / C.I.:");

        txtBuscarCedula.setFont(new java.awt.Font("SansSerif", 0, 12)); // NOI18N
        txtBuscarCedula.addActionListener(this::txtBuscarCedulaActionPerformed);

        btnBuscarCliente.setBackground(new java.awt.Color(27, 56, 134));
        btnBuscarCliente.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnBuscarCliente.setForeground(new java.awt.Color(255, 255, 255));
        btnBuscarCliente.setText("Buscar");
        btnBuscarCliente.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnBuscarCliente.addActionListener(this::btnBuscarClienteActionPerformed);

        lblCliente.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblCliente.setText("Cliente:");

        cmbCliente.setFont(new java.awt.Font("SansSerif", 0, 12)); // NOI18N
        cmbCliente.addActionListener(this::cmbClienteActionPerformed);

        btnNuevoCliente.setBackground(new java.awt.Color(44, 108, 217));
        btnNuevoCliente.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNuevoCliente.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevoCliente.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/AddIcon.png"))); // NOI18N
        btnNuevoCliente.setText("Nuevo");
        btnNuevoCliente.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnNuevoCliente.addActionListener(this::btnNuevoClienteActionPerformed);

        btnModificarCliente.setBackground(new java.awt.Color(27, 56, 134));
        btnModificarCliente.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnModificarCliente.setForeground(new java.awt.Color(255, 255, 255));
        btnModificarCliente.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/EditIcon.png"))); // NOI18N
        btnModificarCliente.setText("Modificar");
        btnModificarCliente.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnModificarCliente.addActionListener(this::btnModificarClienteActionPerformed);

        btnConsumidorFinal.setBackground(new java.awt.Color(230, 238, 248));
        btnConsumidorFinal.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnConsumidorFinal.setForeground(new java.awt.Color(27, 56, 134));
        btnConsumidorFinal.setText("Cliente Rápido");
        btnConsumidorFinal.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnConsumidorFinal.addActionListener(this::btnConsumidorFinalActionPerformed);

        lblTipoPedido.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTipoPedido.setText("Modalidad:");

        cmbTipoPedido.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Mesa", "Para Llevar", "Delivery" }));
        cmbTipoPedido.addActionListener(this::cmbTipoPedidoActionPerformed);

        lblMesa.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblMesa.setText("Mesa en Salón:");

        btnGestionMesas.setBackground(new java.awt.Color(27, 56, 134));
        btnGestionMesas.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnGestionMesas.setForeground(new java.awt.Color(255, 255, 255));
        btnGestionMesas.setText("Mesas");
        btnGestionMesas.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnGestionMesas.addActionListener(this::btnGestionMesasActionPerformed);

        cmbMesa.addActionListener(this::cmbMesaActionPerformed);

        lblCapacidadMesa.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        lblCapacidadMesa.setForeground(new java.awt.Color(102, 102, 102));
        lblCapacidadMesa.setText("Capacidad: -");

        javax.swing.GroupLayout pnlClienteMesaLayout = new javax.swing.GroupLayout(pnlClienteMesa);
        pnlClienteMesa.setLayout(pnlClienteMesaLayout);
        pnlClienteMesaLayout.setHorizontalGroup(
            pnlClienteMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlClienteMesaLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlClienteMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(pnlClienteMesaLayout.createSequentialGroup()
                        .addComponent(lblTipoPedido, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(24, 24, 24)
                        .addComponent(cmbTipoPedido, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlClienteMesaLayout.createSequentialGroup()
                        .addComponent(lblCedula, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtBuscarCedula, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlClienteMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnBuscarCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblMesa, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(pnlClienteMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlClienteMesaLayout.createSequentialGroup()
                        .addGap(39, 39, 39)
                        .addComponent(lblCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnNuevoCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(btnModificarCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(btnConsumidorFinal, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlClienteMesaLayout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbMesa, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnGestionMesas, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblCapacidadMesa, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(412, Short.MAX_VALUE))
        );
        pnlClienteMesaLayout.setVerticalGroup(
            pnlClienteMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlClienteMesaLayout.createSequentialGroup()
                .addGroup(pnlClienteMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlClienteMesaLayout.createSequentialGroup()
                        .addGroup(pnlClienteMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnNuevoCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnModificarCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(pnlClienteMesaLayout.createSequentialGroup()
                                .addGap(2, 2, 2)
                                .addGroup(pnlClienteMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(pnlClienteMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(txtBuscarCedula, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(btnBuscarCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(lblCedula, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(cmbCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btnConsumidorFinal, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(8, 8, 8))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlClienteMesaLayout.createSequentialGroup()
                        .addComponent(lblCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)))
                .addGroup(pnlClienteMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbTipoPedido, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTipoPedido, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblMesa, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbMesa, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGestionMesas, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCapacidadMesa, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = 110;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(6, 0, 0, 0);
        add(pnlClienteMesa, gridBagConstraints);

        pnlDetalles.setBackground(new java.awt.Color(255, 255, 255));
        pnlDetalles.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(205, 224, 242), 3, true), "Datos de la Comanda - Pedido en Curso", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(27, 56, 134))); // NOI18N

        lblProducto.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblProducto.setText("Platillo / Bebida:");

        lblCantidad.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblCantidad.setText("Cant:");

        spnCantidad.setFont(new java.awt.Font("SansSerif", 0, 12)); // NOI18N
        spnCantidad.setModel(new javax.swing.SpinnerNumberModel(1, 1, null, 1));

        lblNotas.setForeground(new java.awt.Color(102, 102, 102));
        lblNotas.setText("Instrucciones de la comanda  (Ej: sin/cebolla, sin/salsa):");

        txtNotas.setFont(new java.awt.Font("SansSerif", 0, 12)); // NOI18N

        btnAgregarPlatillo.setBackground(new java.awt.Color(44, 108, 217));
        btnAgregarPlatillo.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnAgregarPlatillo.setForeground(new java.awt.Color(255, 255, 255));
        btnAgregarPlatillo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/AddIcon.png"))); // NOI18N
        btnAgregarPlatillo.setText(" Agregar");
        btnAgregarPlatillo.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnAgregarPlatillo.setMaximumSize(new java.awt.Dimension(131, 27));
        btnAgregarPlatillo.setMinimumSize(new java.awt.Dimension(131, 27));
        btnAgregarPlatillo.setPreferredSize(new java.awt.Dimension(131, 27));
        btnAgregarPlatillo.addActionListener(this::btnAgregarPlatilloActionPerformed);

        jScrollPaneDetalles.setBackground(new java.awt.Color(255, 255, 255));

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
        tblDetalles.setSelectionBackground(new java.awt.Color(255, 255, 255));
        jScrollPaneDetalles.setViewportView(tblDetalles);

        btnQuitarPlatillo.setBackground(new java.awt.Color(255, 240, 240));
        btnQuitarPlatillo.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnQuitarPlatillo.setForeground(new java.awt.Color(198, 40, 40));
        btnQuitarPlatillo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/ic_anular.png"))); // NOI18N
        btnQuitarPlatillo.setText("Quitar Item");
        btnQuitarPlatillo.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnQuitarPlatillo.addActionListener(this::btnQuitarPlatilloActionPerformed);

        btnLimpiarCarrito.setBackground(new java.awt.Color(245, 247, 250));
        btnLimpiarCarrito.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnLimpiarCarrito.setForeground(new java.awt.Color(102, 102, 102));
        btnLimpiarCarrito.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/EliminarIcon.png"))); // NOI18N
        btnLimpiarCarrito.setText("Vaciar Todo");
        btnLimpiarCarrito.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnLimpiarCarrito.addActionListener(this::btnLimpiarCarritoActionPerformed);

        lblCantItems.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblCantItems.setForeground(new java.awt.Color(27, 56, 134));
        lblCantItems.setText("Items: 0");

        lblTotalTexto.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblTotalTexto.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblTotalTexto.setText("TOTAL:");

        lblTotalMonto.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTotalMonto.setForeground(new java.awt.Color(27, 56, 134));
        lblTotalMonto.setText("$ 0.00");

        btnRegistrarComanda.setBackground(new java.awt.Color(27, 56, 134));
        btnRegistrarComanda.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        btnRegistrarComanda.setForeground(new java.awt.Color(255, 255, 255));
        btnRegistrarComanda.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/RegistroIcon.png"))); // NOI18N
        btnRegistrarComanda.setText("     REGISTRAR COMANDA (ENVIAR A COCINA)");
        btnRegistrarComanda.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnRegistrarComanda.addActionListener(this::btnRegistrarComandaActionPerformed);

        javax.swing.GroupLayout pnlDetallesLayout = new javax.swing.GroupLayout(pnlDetalles);
        pnlDetalles.setLayout(pnlDetallesLayout);
        pnlDetallesLayout.setHorizontalGroup(
            pnlDetallesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDetallesLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlDetallesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPaneDetalles)
                    .addGroup(pnlDetallesLayout.createSequentialGroup()
                        .addGroup(pnlDetallesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlDetallesLayout.createSequentialGroup()
                                .addComponent(lblProducto, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(cmbProducto, javax.swing.GroupLayout.PREFERRED_SIZE, 283, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(39, 39, 39)
                                .addComponent(lblCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(spnCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(pnlDetallesLayout.createSequentialGroup()
                                .addComponent(btnQuitarPlatillo, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnLimpiarCarrito, javax.swing.GroupLayout.PREFERRED_SIZE, 151, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(pnlDetallesLayout.createSequentialGroup()
                                .addComponent(txtNotas, javax.swing.GroupLayout.PREFERRED_SIZE, 400, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnAgregarPlatillo, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(pnlDetallesLayout.createSequentialGroup()
                                .addComponent(lblCantItems, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(393, 393, 393)
                                .addComponent(lblTotalTexto, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(lblTotalMonto, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(lblNotas, javax.swing.GroupLayout.PREFERRED_SIZE, 350, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 68, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlDetallesLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnRegistrarComanda, javax.swing.GroupLayout.PREFERRED_SIZE, 520, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(117, 117, 117))
        );
        pnlDetallesLayout.setVerticalGroup(
            pnlDetallesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDetallesLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlDetallesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblProducto, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbProducto, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(spnCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblNotas, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlDetallesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtNotas, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAgregarPlatillo, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 71, Short.MAX_VALUE)
                .addComponent(jScrollPaneDetalles, javax.swing.GroupLayout.PREFERRED_SIZE, 307, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlDetallesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlDetallesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblTotalTexto, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblTotalMonto, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblCantItems, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlDetallesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnQuitarPlatillo, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLimpiarCarrito, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(45, 45, 45)
                .addComponent(btnRegistrarComanda, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(40, 40, 40))
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 0.55;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(6, 0, 0, 0);
        add(pnlDetalles, gridBagConstraints);

        pnlHistorial.setBackground(new java.awt.Color(255, 255, 255));
        pnlHistorial.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(205, 224, 242), 3, true), "Monitor de Comandas Activas en Salón y Cocina", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(27, 56, 134))); // NOI18N

        btnAvanzarEstado.setBackground(new java.awt.Color(44, 108, 217));
        btnAvanzarEstado.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnAvanzarEstado.setForeground(new java.awt.Color(255, 255, 255));
        btnAvanzarEstado.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/NextIcon.png"))); // NOI18N
        btnAvanzarEstado.setText("Siguiente Fase");
        btnAvanzarEstado.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnAvanzarEstado.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnAvanzarEstado.setMargin(null);
        btnAvanzarEstado.addActionListener(this::btnAvanzarEstadoActionPerformed);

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

        lblLeyenda.setFont(new java.awt.Font("Segoe UI", 2, 13)); // NOI18N
        lblLeyenda.setForeground(new java.awt.Color(102, 102, 102));
        lblLeyenda.setText("Ciclo: → Pendiente → En Cocina → ¡Listo! → Entregado");

        lblNotificacion.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblNotificacion.setForeground(new java.awt.Color(27, 56, 134));
        lblNotificacion.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/HintIcon.png"))); // NOI18N
        lblNotificacion.setText("Haz clic en una comanda para ver detalles o doble clic para ver el ticket completo.");
        lblNotificacion.setVerticalTextPosition(javax.swing.SwingConstants.TOP);

        btnRefrescar.setBackground(new java.awt.Color(240, 244, 250));
        btnRefrescar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnRefrescar.setForeground(new java.awt.Color(27, 56, 134));
        btnRefrescar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/ic_refrescar.png"))); // NOI18N
        btnRefrescar.setText("Refrescar");
        btnRefrescar.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnRefrescar.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        btnRefrescar.setMaximumSize(new java.awt.Dimension(91, 23));
        btnRefrescar.setMinimumSize(new java.awt.Dimension(91, 23));
        btnRefrescar.setPreferredSize(new java.awt.Dimension(91, 23));
        btnRefrescar.addActionListener(this::btnRefrescarActionPerformed);

        btnCancelarComanda.setBackground(new java.awt.Color(211, 47, 47));
        btnCancelarComanda.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnCancelarComanda.setForeground(new java.awt.Color(255, 255, 255));
        btnCancelarComanda.setText("Cancelar Comanda");
        btnCancelarComanda.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnCancelarComanda.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnCancelarComanda.setMargin(null);
        btnCancelarComanda.addActionListener(this::btnCancelarComandaActionPerformed);

        javax.swing.GroupLayout pnlHistorialLayout = new javax.swing.GroupLayout(pnlHistorial);
        pnlHistorial.setLayout(pnlHistorialLayout);
        pnlHistorialLayout.setHorizontalGroup(
            pnlHistorialLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHistorialLayout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(btnRefrescar, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 233, Short.MAX_VALUE)
                .addComponent(btnAvanzarEstado)
                .addGap(32, 32, 32)
                .addComponent(btnCancelarComanda, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(55, 55, 55))
            .addGroup(pnlHistorialLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPaneComandas)
                .addContainerGap())
            .addGroup(pnlHistorialLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlHistorialLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblNotificacion, javax.swing.GroupLayout.PREFERRED_SIZE, 505, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblLeyenda, javax.swing.GroupLayout.PREFERRED_SIZE, 505, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlHistorialLayout.setVerticalGroup(
            pnlHistorialLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHistorialLayout.createSequentialGroup()
                .addGap(37, 37, 37)
                .addGroup(pnlHistorialLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRefrescar, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAvanzarEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCancelarComanda, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(33, 33, 33)
                .addComponent(jScrollPaneComandas, javax.swing.GroupLayout.PREFERRED_SIZE, 406, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblLeyenda, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29)
                .addComponent(lblNotificacion, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.ipadx = 172;
        gridBagConstraints.ipady = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 0.45;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(6, 6, 0, 0);
        add(pnlHistorial, gridBagConstraints);
    }// </editor-fold>//GEN-END:initComponents

    private void btnBuscarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarClienteActionPerformed
        buscarClientePorCedula();
    }//GEN-LAST:event_btnBuscarClienteActionPerformed

    private void cmbClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbClienteActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbClienteActionPerformed

    private void btnNuevoClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoClienteActionPerformed
        String cedulaSugerida = txtBuscarCedula.getText().trim();
        registrarClienteRapidoConCedula(cedulaSugerida.isEmpty() ? null : cedulaSugerida);
    }//GEN-LAST:event_btnNuevoClienteActionPerformed

    private void btnModificarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModificarClienteActionPerformed
        Cliente seleccionado = (Cliente) cmbCliente.getSelectedItem();
        GestionClientesPanel.mostrarEnDialogo(this, seleccionado, this::cargarClientes);

        cargarClientes();
    }//GEN-LAST:event_btnModificarClienteActionPerformed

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

    private void btnGestionMesasActionPerformed(java.awt.event.ActionEvent evt) {
        GestionMesasPanel.mostrarEnDialogo(this, this::cargarMesas);

        cargarMesas();
    }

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
        com.mycompany.vlag.vista.reportes.FrmFiltroReporteComandas dialog = new com.mycompany.vlag.vista.reportes.FrmFiltroReporteComandas(javax.swing.JOptionPane.getFrameForComponent(this), true);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }//GEN-LAST:event_btnReporteComandasActionPerformed

    private void txtBuscarCedulaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarCedulaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBuscarCedulaActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAgregarPlatillo;
    private javax.swing.JButton btnAvanzarEstado;
    private javax.swing.JButton btnBuscarCliente;
    private javax.swing.JButton btnCancelarComanda;
    private javax.swing.JButton btnConsumidorFinal;
    private javax.swing.JButton btnGestionMesas;
    private javax.swing.JButton btnLimpiarCarrito;
    private javax.swing.JButton btnModificarCliente;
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
