package com.mycompany.vlag.dao;

import com.mycompany.vlag.modelo.reporte.FacturaDetalleDTO;
import com.mycompany.vlag.modelo.reporte.VentaPorCajeroDTO;
import com.mycompany.vlag.modelo.reporte.VentaPorMetodoPagoDTO;
import com.mycompany.vlag.modelo.reporte.VentaPorProductoDTO;
import com.mycompany.vlag.util.DatabaseManager;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Consultas para los reportes de facturacion. No modifica datos.
 *
 * @author Yorko
 */
public class ReporteFacturaDAO {

    public List<FacturaDetalleDTO> obtenerDetallePorFechas(Date desde, Date hasta) throws SQLException {
        String sql = "SELECT f.id_factura, f.fecha_pago, f.metodo_pago, f.estado_pago, "
                + "f.total_usd, f.total_bs, p.id_pedido, p.id_mesa, m.numero_mesa, "
                + "e.nombre, e.apellido "
                + "FROM factura f "
                + "JOIN pedido p ON p.id_pedido = f.id_pedido "
                + "LEFT JOIN mesa m ON m.id_mesa = p.id_mesa "
                + "LEFT JOIN empleado e ON e.id_empleado = p.id_empleado "
                + "WHERE DATE(f.fecha_pago) BETWEEN ? AND ? "
                + "ORDER BY f.fecha_pago ASC, f.id_factura ASC";

        List<FacturaDetalleDTO> lista = new ArrayList<>();
        try (Connection c = DatabaseManager.obtenerConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, desde);
            ps.setDate(2, hasta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    FacturaDetalleDTO dto = new FacturaDetalleDTO();
                    dto.setIdFactura(rs.getInt("id_factura"));
                    dto.setFechaPago(rs.getTimestamp("fecha_pago"));
                    dto.setIdPedido(rs.getInt("id_pedido"));
                    int numMesa = rs.getInt("numero_mesa");
                    dto.setNumeroMesa(rs.wasNull() ? null : numMesa);
                    String nombre = rs.getString("nombre");
                    String apellido = rs.getString("apellido");
                    String cajero = "";
                    if (nombre != null) {
                        cajero = nombre;
                    }
                    if (apellido != null) {
                        cajero = (cajero.isEmpty() ? "" : cajero + " ") + apellido;
                    }
                    dto.setNombreCajero(cajero.trim().isEmpty() ? "N/A" : cajero.trim());
                    dto.setMetodoPago(rs.getString("metodo_pago"));
                    dto.setEstadoPago(rs.getString("estado_pago"));
                    dto.setTotalUsd(rs.getBigDecimal("total_usd"));
                    dto.setTotalBs(rs.getBigDecimal("total_bs"));
                    lista.add(dto);
                }
            }
        }
        return lista;
    }

    public List<VentaPorMetodoPagoDTO> obtenerResumenMetodoPago(Date desde, Date hasta) throws SQLException {
        String sql = "SELECT f.metodo_pago AS metodo, "
                + "COUNT(f.id_factura) AS cantidad, "
                + "COALESCE(SUM(f.total_usd), 0) AS total_usd, "
                + "COALESCE(SUM(f.total_bs), 0) AS total_bs "
                + "FROM factura f "
                + "WHERE DATE(f.fecha_pago) BETWEEN ? AND ? "
                + "GROUP BY f.metodo_pago "
                + "ORDER BY total_usd DESC";

        List<VentaPorMetodoPagoDTO> lista = new ArrayList<>();
        try (Connection c = DatabaseManager.obtenerConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, desde);
            ps.setDate(2, hasta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    VentaPorMetodoPagoDTO dto = new VentaPorMetodoPagoDTO();
                    dto.setMetodoPago(rs.getString("metodo"));
                    dto.setCantidadFacturas(rs.getInt("cantidad"));
                    dto.setTotalUsd(rs.getBigDecimal("total_usd"));
                    dto.setTotalBs(rs.getBigDecimal("total_bs"));
                    lista.add(dto);
                }
            }
        }
        return lista;
    }

    public List<VentaPorCajeroDTO> obtenerVentasPorCajero(Date desde, Date hasta) throws SQLException {
        String sql = "SELECT e.id_empleado, e.nombre, e.apellido, "
                + "COUNT(f.id_factura) AS cantidad, "
                + "COALESCE(SUM(f.total_usd), 0) AS total_usd, "
                + "COALESCE(SUM(f.total_bs), 0) AS total_bs "
                + "FROM factura f "
                + "JOIN pedido p ON p.id_pedido = f.id_pedido "
                + "JOIN empleado e ON e.id_empleado = p.id_empleado "
                + "WHERE DATE(f.fecha_pago) BETWEEN ? AND ? "
                + "GROUP BY e.id_empleado, e.nombre, e.apellido "
                + "ORDER BY total_usd DESC";

        List<VentaPorCajeroDTO> lista = new ArrayList<>();
        try (Connection c = DatabaseManager.obtenerConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, desde);
            ps.setDate(2, hasta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    VentaPorCajeroDTO dto = new VentaPorCajeroDTO();
                    dto.setIdEmpleado(rs.getInt("id_empleado"));
                    dto.setNombreCajero(rs.getString("nombre") + " " + rs.getString("apellido"));
                    dto.setCantidadFacturas(rs.getInt("cantidad"));
                    dto.setTotalUsd(rs.getBigDecimal("total_usd"));
                    dto.setTotalBs(rs.getBigDecimal("total_bs"));
                    lista.add(dto);
                }
            }
        }
        return lista;
    }

    public List<VentaPorProductoDTO> obtenerVentasPorProducto(Date desde, Date hasta) throws SQLException {
        String sql = "SELECT pr.id_producto, pr.nombre, c.nombre AS categoria, "
                + "COALESCE(SUM(dp.cantidad), 0) AS cantidad, "
                + "dp.precio_unitario, "
                + "COALESCE(SUM(dp.cantidad * dp.precio_unitario), 0) AS total_usd "
                + "FROM factura f "
                + "JOIN pedido p ON p.id_pedido = f.id_pedido "
                + "JOIN detalle_pedido dp ON dp.id_pedido = p.id_pedido "
                + "JOIN producto pr ON pr.id_producto = dp.id_producto "
                + "JOIN categoria c ON c.id_categoria = pr.id_categoria "
                + "WHERE DATE(f.fecha_pago) BETWEEN ? AND ? "
                + "GROUP BY pr.id_producto, pr.nombre, c.nombre, dp.precio_unitario "
                + "ORDER BY total_usd DESC";

        List<VentaPorProductoDTO> lista = new ArrayList<>();
        try (Connection c = DatabaseManager.obtenerConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, desde);
            ps.setDate(2, hasta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    VentaPorProductoDTO dto = new VentaPorProductoDTO();
                    dto.setIdProducto(rs.getInt("id_producto"));
                    dto.setNombreProducto(rs.getString("nombre"));
                    dto.setNombreCategoria(rs.getString("categoria"));
                    dto.setCantidadVendida(rs.getInt("cantidad"));
                    dto.setPrecioUnitarioUsd(rs.getBigDecimal("precio_unitario"));
                    dto.setTotalUsd(rs.getBigDecimal("total_usd"));
                    lista.add(dto);
                }
            }
        }
        return lista;
    }

    // Evitar BigDecimal nulos en reportes
    public BigDecimal valorSeguro(BigDecimal valor) {
        return (valor == null ? BigDecimal.ZERO : valor);
    }
}
