package com.mycompany.vlag.dao;

import com.mycompany.vlag.modelo.reporte.ComandaReporteDTO;
import com.mycompany.vlag.modelo.reporte.ComandaReporteResumenDTO;
import com.mycompany.vlag.util.DatabaseManager;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Consultas para el reporte operativo de comandas. No modifica datos.
 */
public class ReporteComandaDAO {

    public List<ComandaReporteDTO> obtenerComandasPorFechas(Date desde, Date hasta) throws SQLException {
        String sql = "SELECT p.id_pedido, p.id_mesa, m.numero_mesa, "
                + "p.fecha_hora AS hora_recepcion, f.fecha_pago AS hora_final, p.estado, "
                + "COALESCE(GROUP_CONCAT(CONCAT(pr.nombre, ' x', dp.cantidad) SEPARATOR ', '), 'Sin items') AS items "
                + "FROM pedido p "
                + "LEFT JOIN mesa m ON m.id_mesa = p.id_mesa "
                + "LEFT JOIN factura f ON f.id_pedido = p.id_pedido "
                + "LEFT JOIN detalle_pedido dp ON dp.id_pedido = p.id_pedido "
                + "LEFT JOIN producto pr ON pr.id_producto = dp.id_producto "
                + "WHERE DATE(p.fecha_hora) BETWEEN ? AND ? "
                + "GROUP BY p.id_pedido, p.id_mesa, m.numero_mesa, p.fecha_hora, f.fecha_pago, p.estado "
                + "ORDER BY p.id_pedido DESC";

        List<ComandaReporteDTO> lista = new ArrayList<>();
        try (Connection c = DatabaseManager.obtenerConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, desde);
            ps.setDate(2, hasta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ComandaReporteDTO dto = new ComandaReporteDTO();
                    dto.setIdComanda(rs.getInt("id_pedido"));
                    int idMesa = rs.getInt("id_mesa");
                    if (!rs.wasNull()) {
                        dto.setNumeroMesa(idMesa);
                    }
                    Integer numeroMesa = (Integer) rs.getObject("numero_mesa");
                    dto.setNumeroMesa(numeroMesa);
                    dto.setHoraRecepcion(rs.getTimestamp("hora_recepcion"));
                    dto.setHoraFinal(rs.getTimestamp("hora_final"));
                    String estado = rs.getString("estado");
                    dto.setEstado(estado == null ? "Pendiente" : estado);
                    dto.setUbicacion((numeroMesa != null && numeroMesa > 0)
                            ? "Mesa " + numeroMesa
                            : (idMesa <= 0 ? "Mostrador" : "Mostrador"));
                    dto.setItems(rs.getString("items"));
                    lista.add(dto);
                }
            }
        }
        return lista;
    }

    public ComandaReporteResumenDTO obtenerResumen(Date desde, Date hasta) throws SQLException {
        String sql = "SELECT COUNT(*) AS total, "
                + "SUM(CASE WHEN estado = 'Entregado' THEN 1 ELSE 0 END) AS completadas, "
                + "SUM(CASE WHEN estado = 'Cancelado' THEN 1 ELSE 0 END) AS canceladas "
                + "FROM pedido "
                + "WHERE DATE(fecha_hora) BETWEEN ? AND ?";

        ComandaReporteResumenDTO resumen = new ComandaReporteResumenDTO();
        try (Connection c = DatabaseManager.obtenerConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, desde);
            ps.setDate(2, hasta);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    resumen.setTotalComandas(rs.getInt("total"));
                    resumen.setComandasCompletadas(rs.getInt("completadas"));
                    resumen.setComandasCanceladas(rs.getInt("canceladas"));
                }
            }
        }
        return resumen;
    }
}
