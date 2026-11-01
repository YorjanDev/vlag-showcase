/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.servicio;

/**
 *
 * @author cj
 */
import com.mycompany.vlag.dao.MesaDAO;
import com.mycompany.vlag.dao.PedidoDAO;
import com.mycompany.vlag.dao.ProductoDAO;
import com.mycompany.vlag.modelo.Cliente;
import com.mycompany.vlag.modelo.DetallePedido;
import com.mycompany.vlag.modelo.Mesa;
import com.mycompany.vlag.modelo.Pedido;
import com.mycompany.vlag.modelo.Producto;
import com.mycompany.vlag.modelo.Usuario;
import com.mycompany.vlag.util.DatabaseManager;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;


public class GestionComandas {
    
    private final PedidoDAO pedidoDAO;
    private final MesaDAO mesaDAO;
    private final ProductoDAO productoDAO;
    
    public GestionComandas() {
        this.pedidoDAO = new PedidoDAO();
        this.mesaDAO = new MesaDAO();
        this.productoDAO = new ProductoDAO();
    }
   
    public int registrarComanda(Pedido pedido) throws ReglaNegocioException, SQLException {
        // 1. Validaciones previas de negocio
        validarComanda(pedido);
        Connection conn = null;
        try {
            conn = DatabaseManager.obtenerConexion();
            conn.setAutoCommit(false); // Iniciar Transacción SQL
            // Paso A: Guardar cabecera de la comanda y obtener id generado
            int idPedidoGenerado = pedidoDAO.crearPedido(pedido, conn);
            // Paso B: Guardar cada platillo del pedido
            for (DetallePedido detalle : pedido.getDetalles()) {
                detalle.setIdPedido(idPedidoGenerado);
                pedidoDAO.insertarDetalle(detalle, conn);
            }
            // Paso C: Si el pedido es en mesa, cambiar su estado a 'Ocupada'
            if (pedido.getIdMesa() != null && pedido.getIdMesa() > 0) {
                mesaDAO.actualizarEstadoMesa(pedido.getIdMesa(), "Ocupada", conn);
            }
            conn.commit(); // Confirmar la transacción: todo se guarda con éxito
            return idPedidoGenerado;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Deshacer cualquier cambio si algo falla
                    System.err.println("Transacción de Comanda revertida con ROLLBACK por error: " + e.getMessage());
                } catch (SQLException exRollback) {
                    System.err.println("Error al revertir transacción: " + exRollback.getMessage());
                }
            }
            throw new SQLException("Error al registrar la comanda en la base de datos: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException exClose) {
                    System.err.println("Error al cerrar conexión: " + exClose.getMessage());
                }
            }
        }
    }
   
    public boolean cambiarEstadoComanda(int idPedido, String nuevoEstado) throws ReglaNegocioException, SQLException {
        Pedido pedido = pedidoDAO.obtenerPorId(idPedido);
        if (pedido == null) {
            throw new ReglaNegocioException("La comanda seleccionada no existe.");
        }
        boolean actualizado = pedidoDAO.actualizarEstadoPedido(idPedido, nuevoEstado);
        // Si la comanda finalizó o se canceló, liberar la mesa
        if (actualizado && ("Entregado".equalsIgnoreCase(nuevoEstado) || "Cancelado".equalsIgnoreCase(nuevoEstado))) {
            if (pedido.getIdMesa() != null && pedido.getIdMesa() > 0) {
                mesaDAO.actualizarEstadoMesa(pedido.getIdMesa(), "Libre");
            }
        }
        return actualizado;
    }
    
    public boolean cancelarComanda(int idPedido, Usuario usuarioEnSesion) throws ReglaNegocioException, SQLException {
        Pedido pedido = pedidoDAO.obtenerPorId(idPedido);
        if (pedido == null) {
            throw new ReglaNegocioException("La comanda no existe.");
        }
        if ("Cancelado".equalsIgnoreCase(pedido.getEstado())) {
            throw new ReglaNegocioException("La comanda ya se encuentra cancelada.");
        }
        // Regla: si ya está en preparación, solo un Administrador puede cancelarla
        if (!"Pendiente".equalsIgnoreCase(pedido.getEstado())) {
            boolean esAdmin = usuarioEnSesion != null && usuarioEnSesion.getRol() != null
                && "Administrador".equalsIgnoreCase(usuarioEnSesion.getRol().trim());
            if (!esAdmin) {
                throw new ReglaNegocioException("La comanda ya está en cocina (" + pedido.getEstado() + 
                        "). Solo un Administrador puede cancelarla.");
            }
        }
        return cambiarEstadoComanda(idPedido, "Cancelado");
    }
    // --- Métodos de consulta para la vista ---
    public List<Pedido> listarComandas() throws SQLException {
        return pedidoDAO.listarTodasLasComandas();
    }
    public List<Mesa> listarMesasDisponibles() throws SQLException {
        return mesaDAO.listarMesasDisponibles();
    }

    public List<Mesa> listarTodasLasMesas() throws SQLException {
        return mesaDAO.listarTodasLasMesas();
    }

    public void guardarMesa(Mesa mesa) throws ReglaNegocioException, SQLException {
        if (mesa == null) {
            throw new ReglaNegocioException("Los datos de la mesa son inválidos.");
        }
        if (mesa.getNumeroMesa() <= 0) {
            throw new ReglaNegocioException("El número de mesa debe ser un entero positivo.");
        }
        if (mesa.getCapacidad() <= 0) {
            throw new ReglaNegocioException("La capacidad de puestos de la mesa debe ser mayor a 0.");
        }
        if (mesaDAO.existeNumeroMesa(mesa.getNumeroMesa(), mesa.getIdMesa())) {
            throw new ReglaNegocioException("Ya existe una mesa con el número " + mesa.getNumeroMesa());
        }
        if (mesa.getIdMesa() > 0) {
            boolean ok = mesaDAO.actualizarMesa(mesa);
            if (!ok) {
                throw new ReglaNegocioException("No se pudo actualizar la mesa.");
            }
        } else {
            boolean ok = mesaDAO.crearMesa(mesa);
            if (!ok) {
                throw new ReglaNegocioException("No se pudo registrar la nueva mesa.");
            }
        }
    }

    public void eliminarMesa(int idMesa) throws ReglaNegocioException, SQLException {
        if (idMesa <= 0) {
            throw new ReglaNegocioException("Debe seleccionar una mesa válida para eliminar.");
        }
        Mesa m = mesaDAO.obtenerPorId(idMesa);
        if (m == null) {
            throw new ReglaNegocioException("La mesa no existe.");
        }
        if ("Ocupada".equalsIgnoreCase(m.getEstado())) {
            throw new ReglaNegocioException("No se puede eliminar la mesa porque actualmente está 'Ocupada'.");
        }
        if (mesaDAO.tienePedidosAsociados(idMesa)) {
            throw new ReglaNegocioException("No se puede eliminar la mesa porque tiene comandas registradas en el historial. Puede modificar su capacidad o número.");
        }
        boolean ok = mesaDAO.eliminarMesa(idMesa);
        if (!ok) {
            throw new ReglaNegocioException("No se pudo eliminar la mesa.");
        }
    }

    public void unirMesas(int idPrincipal, int idSecundaria) throws ReglaNegocioException, SQLException {
        if (idPrincipal <= 0 || idSecundaria <= 0) {
            throw new ReglaNegocioException("Debe seleccionar ambas mesas para realizar la unión.");
        }
        if (idPrincipal == idSecundaria) {
            throw new ReglaNegocioException("No se puede unir una mesa consigo misma.");
        }
        Mesa principal = mesaDAO.obtenerPorId(idPrincipal);
        Mesa secundaria = mesaDAO.obtenerPorId(idSecundaria);
        if (principal == null || secundaria == null) {
            throw new ReglaNegocioException("Una de las mesas seleccionadas no existe.");
        }
        if (!"Libre".equalsIgnoreCase(principal.getEstado()) && !"Unida".equalsIgnoreCase(principal.getEstado())) {
            throw new ReglaNegocioException("La mesa principal debe estar 'Libre' para unirle otra mesa.");
        }
        if (!"Libre".equalsIgnoreCase(secundaria.getEstado())) {
            throw new ReglaNegocioException("La mesa secundaria a unir debe estar en estado 'Libre'.");
        }
        if (secundaria.estaUnidaAotra()) {
            throw new ReglaNegocioException("La mesa " + secundaria.getNumeroMesa() + " ya se encuentra unida a otra mesa.");
        }
        boolean ok = mesaDAO.unirMesas(idPrincipal, idSecundaria);
        if (!ok) {
            throw new ReglaNegocioException("No se pudo completar la unión de mesas.");
        }
    }

    public void desunirMesa(int idSecundaria) throws ReglaNegocioException, SQLException {
        if (idSecundaria <= 0) {
            throw new ReglaNegocioException("Debe seleccionar una mesa válida para separar.");
        }
        Mesa m = mesaDAO.obtenerPorId(idSecundaria);
        if (m == null) {
            throw new ReglaNegocioException("La mesa no existe.");
        }
        if ("Ocupada".equalsIgnoreCase(m.getEstado())) {
            throw new ReglaNegocioException("No se puede separar una mesa mientras se encuentre 'Ocupada'.");
        }
        boolean ok = mesaDAO.desunirMesa(idSecundaria);
        if (!ok) {
            throw new ReglaNegocioException("No se pudo separar la mesa.");
        }
    }

    public void desunirTodasLasMesas(int idPrincipal) throws ReglaNegocioException, SQLException {
        if (idPrincipal <= 0) {
            throw new ReglaNegocioException("Debe seleccionar una mesa válida.");
        }
        Mesa m = mesaDAO.obtenerPorId(idPrincipal);
        if (m == null) {
            throw new ReglaNegocioException("La mesa no existe.");
        }
        if ("Ocupada".equalsIgnoreCase(m.getEstado())) {
            throw new ReglaNegocioException("No se pueden separar las mesas mientras la mesa principal esté 'Ocupada'.");
        }
        mesaDAO.desunirTodasLasMesasDe(idPrincipal);
    }
    public List<Producto> listarProductosDisponibles() throws SQLException {
        return productoDAO.listarProductosDisponibles();
    }
    public List<DetallePedido> obtenerDetallesComanda(int idPedido) throws SQLException {
        return pedidoDAO.obtenerDetallesPorPedido(idPedido);
    }
    
    
    private void validarComanda(Pedido pedido) throws ReglaNegocioException, SQLException {
        if (pedido == null) {
            throw new ReglaNegocioException("Datos de comanda inválidos.");
        }
        if (pedido.getIdCliente() <= 0) {
            throw new ReglaNegocioException("Debe seleccionar un cliente.");
        }
        if (pedido.getIdEmpleado() <= 0) {
            throw new ReglaNegocioException("No hay un empleado/mesero asignado a la comanda.");
        }
        if (pedido.getDetalles() == null || pedido.getDetalles().isEmpty()) {
            throw new ReglaNegocioException("Debe agregar al menos un platillo a la comanda.");
        }
        // Si es pedido en mesa, validar que seleccionó mesa y que no esté ocupada
        if ("Mesa".equalsIgnoreCase(pedido.getTipoPedido())) {
            if (pedido.getIdMesa() == null || pedido.getIdMesa() <= 0) {
                throw new ReglaNegocioException("Debe seleccionar una mesa para pedidos en salón.");
            }
            if (pedidoDAO.mesaTieneComandaActiva(pedido.getIdMesa())) {
                throw new ReglaNegocioException("La mesa seleccionada ya tiene una comanda activa.");
            }
        }
        // Validar cantidades de platillos
        for (DetallePedido d : pedido.getDetalles()) {
            if (d.getCantidad() <= 0) {
                throw new ReglaNegocioException("La cantidad de cada producto debe ser mayor a 0.");
            }
            if (d.getPrecioUnitarioUsd() == null || d.getPrecioUnitarioUsd().compareTo(BigDecimal.ZERO) <= 0) {
                throw new ReglaNegocioException("Precio inválido para el platillo: " + d.getNombreProducto());
            }
        }
    }
    
    
    public List<Cliente> listarClientes() {
        return new com.mycompany.vlag.dao.ClienteDAO().listarClientes();
    }

    public Cliente buscarClientePorCedula(String cedula) throws SQLException {
        return new com.mycompany.vlag.dao.ClienteDAO().buscarPorCedula(cedula);
    }

    public void guardarCliente(Cliente cliente) throws ReglaNegocioException, SQLException {
        if (cliente == null) {
            throw new ReglaNegocioException("Los datos del cliente son inválidos.");
        }
        if (cliente.getNombre() == null || cliente.getNombre().trim().isEmpty()) {
            throw new ReglaNegocioException("El nombre del cliente es obligatorio.");
        }
        if (cliente.getCedula() == null || cliente.getCedula().trim().isEmpty()) {
            throw new ReglaNegocioException("La cédula del cliente es obligatoria.");
        }
        com.mycompany.vlag.dao.ClienteDAO cDao = new com.mycompany.vlag.dao.ClienteDAO();
        if (cDao.existeCedulaEnOtroCliente(cliente.getCedula(), cliente.getIdCliente())) {
            throw new ReglaNegocioException("Ya existe otro cliente registrado con la cédula " + cliente.getCedula());
        }
        if (cliente.getIdCliente() > 0) {
            boolean ok = cDao.actualizarCliente(cliente);
            if (!ok) {
                throw new ReglaNegocioException("No se pudo actualizar la información del cliente.");
            }
        } else {
            boolean ok = cDao.crearCliente(cliente);
            if (!ok) {
                throw new ReglaNegocioException("No se pudo registrar el nuevo cliente en el sistema.");
            }
        }
    }

    public void eliminarCliente(int idCliente) throws ReglaNegocioException, SQLException {
        if (idCliente <= 0) {
            throw new ReglaNegocioException("Debe seleccionar un cliente válido para eliminar.");
        }
        com.mycompany.vlag.dao.ClienteDAO cDao = new com.mycompany.vlag.dao.ClienteDAO();
        Cliente c = cDao.buscarPorId(idCliente);
        if (c != null && ("0".equals(c.getCedula()) || (c.getNombre() != null && (c.getNombre().toLowerCase().contains("consumidor") || c.getNombre().toLowerCase().contains("cliente r"))))) {
            throw new ReglaNegocioException("No está permitido eliminar el registro de 'Cliente Rápido'.");
        }
        if (cDao.tienePedidosAsociados(idCliente)) {
            throw new ReglaNegocioException("No se puede eliminar este cliente porque posee comandas registradas en el historial. Puede modificar sus datos si se cometió una equivocación.");
        }
        boolean ok = cDao.eliminarCliente(idCliente);
        if (!ok) {
            throw new ReglaNegocioException("No se pudo eliminar el cliente seleccionado.");
        }
    }
    public Cliente registrarClienteRapido(String nombre, String apellido, String cedula, String telefono) 
            throws ReglaNegocioException, SQLException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ReglaNegocioException("El nombre del cliente es obligatorio.");
        }
        if (cedula == null || cedula.trim().isEmpty()) {
            throw new ReglaNegocioException("La cédula del cliente es obligatoria.");
        }
        com.mycompany.vlag.dao.ClienteDAO cDao = new com.mycompany.vlag.dao.ClienteDAO();
        if (cDao.buscarPorCedula(cedula) != null) {
            throw new ReglaNegocioException("Ya existe un cliente registrado con la cédula " + cedula);
        }
        Cliente nuevo = new Cliente();
        nuevo.setNombre(nombre.trim());
        nuevo.setApellido(apellido != null ? apellido.trim() : "");
        nuevo.setCedula(cedula.trim());
        nuevo.setTelefono(telefono != null ? telefono.trim() : "");
        nuevo.setDireccion("Restaurante Vegalia");
        if (cDao.crearCliente(nuevo)) {
            return nuevo;
        }
        throw new ReglaNegocioException("No se pudo registrar el cliente en la base de datos.");
    }
    public Cliente obtenerConsumidorFinal() throws SQLException {
        return new com.mycompany.vlag.dao.ClienteDAO().obtenerOCrearConsumidorFinal();
    }
}
