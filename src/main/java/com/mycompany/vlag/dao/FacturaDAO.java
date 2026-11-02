package com.mycompany.vlag.dao;

import com.mycompany.vlag.modelo.ComandaPendiente;
import com.mycompany.vlag.modelo.Factura;
import com.mycompany.vlag.util.DatabaseManager;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO para la gestión de facturas y cobros
 */
public class FacturaDAO {

    // Registrar pago y emitir factura
    public boolean emitirFactura(Factura factura) throws SQLException {
        String sqlFactura = "INSERT INTO factura (id_pedido, id_tasa, fecha_pago, total_usd, total_bs, metodo_pago, estado_pago) " +
                            "VALUES (?, ?, NOW(), ?, ?, ?, 'Pagado')";
        String sqlActualizarPedido = "UPDATE pedido SET estado = 'Cancelado' WHERE id_pedido = ?";
        String sqlLiberarMesa = "UPDATE mesa m JOIN pedido p ON m.id_mesa = p.id_mesa " +
                                "SET m.estado = 'Libre' WHERE p.id_pedido = ?";

        Connection con = null;
        try {
            con = DatabaseManager.obtenerConexion();
            con.setAutoCommit(false);

            // Insertar factura
            try (PreparedStatement stmtFactura = con.prepareStatement(sqlFactura, Statement.RETURN_GENERATED_KEYS)) {
                stmtFactura.setInt(1, factura.getIdPedido());
                stmtFactura.setInt(2, factura.getIdTasa());
                stmtFactura.setBigDecimal(3, factura.getTotalUsd());
                stmtFactura.setBigDecimal(4, factura.getTotalBs());
                stmtFactura.setString(5, factura.getMetodoPago());

                int filas = stmtFactura.executeUpdate();
                if (filas == 0) {
                    throw new SQLException("No se pudo crear el registro de la factura.");
                }

                try (ResultSet keys = stmtFactura.getGeneratedKeys()) {
                    if (keys.next()) {
                        factura.setIdFactura(keys.getInt(1));
                    }
                }
            }

            // Actualizar estado del pedido
            try (PreparedStatement stmtPedido = con.prepareStatement(sqlActualizarPedido)) {
                stmtPedido.setInt(1, factura.getIdPedido());
                stmtPedido.executeUpdate();
            }

            // Liberar la mesa
            try (PreparedStatement stmtMesa = con.prepareStatement(sqlLiberarMesa)) {
                stmtMesa.setInt(1, factura.getIdPedido());
                stmtMesa.executeUpdate();
            }

            con.commit();
            return true;

        } catch (SQLException e) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException ex) {
                    System.err.println("Error al hacer rollback: " + ex.getMessage());
                }
            }
            throw e;
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException e) {
                    System.err.println("Error al cerrar conexión: " + e.getMessage());
                }
            }
        }
    }

    // Consultar el historial de facturas
    public List<Factura> listarHistorialFacturas() throws SQLException {
        List<Factura> historial = new ArrayList<>();
        String sql = "SELECT f.id_factura, f.id_pedido, f.id_tasa, f.fecha_pago, f.total_usd, f.total_bs, " +
                     "       f.metodo_pago, f.estado_pago, " +
                     "       CONCAT(c.nombre, ' ', c.apellido) AS nombre_cliente, " +
                     "       c.cedula AS cedula_cliente, " +
                     "       m.numero_mesa, " +
                     "       t.valor_bs_por_usd AS valor_tasa " +
                     "FROM factura f " +
                     "JOIN pedido p ON f.id_pedido = p.id_pedido " +
                     "JOIN gestion_cliente c ON p.id_cliente = c.id_cliente " +
                     "LEFT JOIN mesa m ON p.id_mesa = m.id_mesa " +
                     "JOIN tasa_cambio t ON f.id_tasa = t.id_tasa " +
                     "ORDER BY f.fecha_pago DESC";

        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Factura f = new Factura();
                f.setIdFactura(rs.getInt("id_factura"));
                f.setIdPedido(rs.getInt("id_pedido"));
                f.setIdTasa(rs.getInt("id_tasa"));

                Timestamp ts = rs.getTimestamp("fecha_pago");
                if (ts != null) {
                    f.setFechaPago(ts.toLocalDateTime());
                }

                f.setTotalUsd(rs.getBigDecimal("total_usd"));
                f.setTotalBs(rs.getBigDecimal("total_bs"));
                f.setMetodoPago(rs.getString("metodo_pago"));
                f.setEstadoPago(rs.getString("estado_pago"));

                f.setNombreCliente(rs.getString("nombre_cliente"));
                f.setCedulaCliente(String.valueOf(rs.getInt("cedula_cliente")));

                int numMesa = rs.getInt("numero_mesa");
                if (!rs.wasNull()) {
                    f.setNumeroMesa(numMesa);
                }

                f.setValorTasaBcv(rs.getBigDecimal("valor_tasa"));
                historial.add(f);
            }
        }
        return historial;
    }

    // Anular factura por ID
    public boolean anularFactura(int idFactura) throws SQLException {
        String sql = "UPDATE factura SET estado_pago = 'Anulada' " +
                     "WHERE id_factura = ? AND estado_pago = 'Pagado'";

        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, idFactura);
            int filas = stmt.executeUpdate();
            return filas > 0;
        }
    }

    // Ventas por método de pago para el cierre de caja
    public Map<String, BigDecimal[]> obtenerVentasPorMetodoPago(LocalDate fecha) throws SQLException {
        Map<String, BigDecimal[]> resultados = new LinkedHashMap<>();
        String sql = "SELECT metodo_pago, SUM(total_usd) AS suma_usd, SUM(total_bs) AS suma_bs " +
                     "FROM factura " +
                     "WHERE DATE(fecha_pago) = ? AND estado_pago = 'Pagado' " +
                     "GROUP BY metodo_pago";

        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setDate(1, java.sql.Date.valueOf(fecha));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String metodo = rs.getString("metodo_pago");
                    BigDecimal sumaUsd = rs.getBigDecimal("suma_usd");
                    BigDecimal sumaBs = rs.getBigDecimal("suma_bs");
                    resultados.put(metodo, new BigDecimal[]{sumaUsd, sumaBs});
                }
            }
        }
        return resultados;
    }

    public double obtenerIngresosHoy() {
        String sql = "SELECT SUM(total_usd) FROM factura WHERE DATE(fecha_pago) = CURDATE()";
        
        try (Connection con = DatabaseManager.obtenerConexion();
                
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
        System.err.println("Error al cargar ingresos hoy: " + e.getMessage());
        }
        return 0.0;
    }
    
    public double obtenerIngresosAyer() {
        String sql = "SELECT SUM(total_usd) FROM factura WHERE DATE(fecha_pago) = CURDATE() - INTERVAL 1 DAY";
        
        try (Connection con = DatabaseManager.obtenerConexion();
                
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
        System.err.println("Error ingresos ayer: " + e.getMessage());
        }
        return 0.0;
    }
    // Facturas y comandas pagadas en una fecha específica para detalle de cierre
    public List<Factura> obtenerFacturasPorFecha(LocalDate fecha) throws SQLException {
        List<Factura> lista = new ArrayList<>();
        String sql = "SELECT f.id_factura, f.id_pedido, f.id_tasa, f.fecha_pago, f.total_usd, f.total_bs, " +
                     "       f.metodo_pago, f.estado_pago, " +
                     "       CONCAT(c.nombre, ' ', c.apellido) AS nombre_cliente, " +
                     "       c.cedula AS cedula_cliente, " +
                     "       m.numero_mesa, " +
                     "       t.valor_bs_por_usd AS valor_tasa " +
                     "FROM factura f " +
                     "JOIN pedido p ON f.id_pedido = p.id_pedido " +
                     "JOIN gestion_cliente c ON p.id_cliente = c.id_cliente " +
                     "LEFT JOIN mesa m ON p.id_mesa = m.id_mesa " +
                     "JOIN tasa_cambio t ON f.id_tasa = t.id_tasa " +
                     "WHERE DATE(f.fecha_pago) = ? AND f.estado_pago = 'Pagado' " +
                     "ORDER BY f.fecha_pago ASC";

        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setDate(1, java.sql.Date.valueOf(fecha));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Factura f = new Factura();
                    f.setIdFactura(rs.getInt("id_factura"));
                    f.setIdPedido(rs.getInt("id_pedido"));
                    f.setIdTasa(rs.getInt("id_tasa"));

                    Timestamp ts = rs.getTimestamp("fecha_pago");
                    if (ts != null) {
                        f.setFechaPago(ts.toLocalDateTime());
                    }

                    f.setTotalUsd(rs.getBigDecimal("total_usd"));
                    f.setTotalBs(rs.getBigDecimal("total_bs"));
                    f.setMetodoPago(rs.getString("metodo_pago"));
                    f.setEstadoPago(rs.getString("estado_pago"));

                    f.setNombreCliente(rs.getString("nombre_cliente"));
                    f.setCedulaCliente(String.valueOf(rs.getInt("cedula_cliente")));

                    int numMesa = rs.getInt("numero_mesa");
                    if (!rs.wasNull()) {
                        f.setNumeroMesa(numMesa);
                    }

                    f.setValorTasaBcv(rs.getBigDecimal("valor_tasa"));
                    lista.add(f);
                }
            }
        }
        return lista;
    }

    // Obtener los productos consumidos en una comanda
    public List<Object[]> obtenerItemsConsumoPedido(int idPedido) throws SQLException {
        List<Object[]> items = new ArrayList<>();
        String sql = "SELECT p.nombre, dp.cantidad, dp.precio_unitario_usd, " +
                     "       (dp.cantidad * dp.precio_unitario_usd) AS subtotal_usd " +
                     "FROM detalle_pedido dp " +
                     "JOIN producto p ON dp.id_producto = p.id_producto " +
                     "WHERE dp.id_pedido = ?";

        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, idPedido);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String nombre = rs.getString("nombre");
                    int cantidad = rs.getInt("cantidad");
                    BigDecimal precioUnit = rs.getBigDecimal("precio_unitario_usd");
                    BigDecimal subtotal = rs.getBigDecimal("subtotal_usd");
                    items.add(new Object[]{nombre, cantidad, precioUnit, subtotal});
                }
            }
        }
        return items;
    }

    // Listar comandas pendientes por cobrar
    public List<ComandaPendiente> listarComandasPendientes() throws SQLException {
        List<ComandaPendiente> lista = new ArrayList<>();
        String sql = "SELECT p.id_pedido, p.id_mesa, m.numero_mesa, p.id_cliente, " +
                     "       CONCAT(c.nombre, ' ', c.apellido) AS nombre_cliente, c.cedula, " +
                     "       p.tipo_pedido, p.estado, p.fecha_hora " +
                     "FROM pedido p " +
                     "JOIN gestion_cliente c ON p.id_cliente = c.id_cliente " +
                     "LEFT JOIN mesa m ON p.id_mesa = m.id_mesa " +
                     "WHERE p.estado != 'Cancelado' AND p.estado != 'Anulado' " +
                     "ORDER BY p.id_pedido ASC";

        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                ComandaPendiente cp = new ComandaPendiente();
                cp.setIdPedido(rs.getInt("id_pedido"));
                int idMesa = rs.getInt("id_mesa");
                if (!rs.wasNull()) cp.setIdMesa(idMesa);
                int numMesa = rs.getInt("numero_mesa");
                if (!rs.wasNull()) cp.setNumeroMesa(numMesa);
                cp.setIdCliente(rs.getInt("id_cliente"));
                cp.setNombreCliente(rs.getString("nombre_cliente"));
                cp.setCedulaCliente(String.valueOf(rs.getInt("cedula")));
                cp.setTipoPedido(rs.getString("tipo_pedido"));
                cp.setEstado(rs.getString("estado"));
                Timestamp ts = rs.getTimestamp("fecha_hora");
                if (ts != null) cp.setFechaHora(ts.toLocalDateTime());

                lista.add(cp);
            }
        }
        return lista;
    }
}
