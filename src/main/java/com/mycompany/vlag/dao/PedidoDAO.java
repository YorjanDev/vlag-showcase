/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.dao;

/**
 *
 * @author cj
 */
import com.mycompany.vlag.modelo.DetallePedido;
import com.mycompany.vlag.modelo.Pedido;
import com.mycompany.vlag.util.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO { 
     public int crearPedido(Pedido pedido, Connection conn) throws SQLException {
        String sql = "INSERT INTO pedido (id_empleado, id_mesa, id_cliente, tipo_pedido, estado) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, pedido.getIdEmpleado());
            // id_mesa puede ser null si el pedido es 'Para Llevar'
            if (pedido.getIdMesa() != null && pedido.getIdMesa() > 0) {
                stmt.setInt(2, pedido.getIdMesa());
            } else {
                stmt.setNull(2, Types.INTEGER);
            }
            stmt.setInt(3, pedido.getIdCliente());
            stmt.setString(4, pedido.getTipoPedido() != null ? pedido.getTipoPedido() : "Mesa");
            stmt.setString(5, pedido.getEstado() != null ? pedido.getEstado() : "Pendiente");
            int filas = stmt.executeUpdate();
            if (filas > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int idGenerado = generatedKeys.getInt(1);
                        pedido.setIdPedido(idGenerado);
                        return idGenerado;
                    }
                }
            }
            throw new SQLException("No se pudo crear el pedido: MariaDB no generó un ID.");
        }
    }
   
    public boolean insertarDetalle(DetallePedido detalle, Connection conn) throws SQLException {
        String sql = "INSERT INTO detalle_pedido (id_pedido, id_producto, cantidad, precio_unitario_usd, notas) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, detalle.getIdPedido());
            stmt.setInt(2, detalle.getIdProducto());
            stmt.setInt(3, detalle.getCantidad());
            stmt.setBigDecimal(4, detalle.getPrecioUnitarioUsd());
            stmt.setString(5, detalle.getNotas());
            return stmt.executeUpdate() > 0;
        }
    }
   
    public boolean actualizarEstadoPedido(int idPedido, String nuevoEstado, Connection conn) throws SQLException {
        String sql = "UPDATE pedido SET estado = ? WHERE id_pedido = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nuevoEstado);
            stmt.setInt(2, idPedido);
            return stmt.executeUpdate() > 0;
        }
    }
  
    public boolean actualizarEstadoPedido(int idPedido, String nuevoEstado) throws SQLException {
        try (Connection con = DatabaseManager.obtenerConexion()) {
            return actualizarEstadoPedido(idPedido, nuevoEstado, con);
        }
    }
   
    public Pedido obtenerPorId(int idPedido) throws SQLException {
        String sql = "SELECT p.id_pedido, p.id_empleado, e.nombre AS nombre_empleado, " +
                     "       p.id_mesa, m.numero_mesa, " +
                     "       p.id_cliente, CONCAT(c.nombre, ' ', c.apellido) AS nombre_cliente, " +
                     "       p.fecha_hora, p.tipo_pedido, p.estado " +
                     "FROM pedido p " +
                     "JOIN empleado e ON p.id_empleado = e.id_empleado " +
                     "JOIN gestion_cliente c ON p.id_cliente = c.id_cliente " +
                     "LEFT JOIN mesa m ON p.id_mesa = m.id_mesa " +
                     "WHERE p.id_pedido = ?";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, idPedido);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Pedido p = mapResultSetAPedido(rs);
                    p.setDetalles(obtenerDetallesPorPedido(idPedido));
                    return p;
                }
            }
        }
        return null;
    }
    
    public List<Pedido> listarTodasLasComandas() throws SQLException {
        List<Pedido> lista = new ArrayList<>();
        String sql = "SELECT p.id_pedido, p.id_empleado, e.nombre AS nombre_empleado, " +
                     "       p.id_mesa, m.numero_mesa, " +
                     "       p.id_cliente, CONCAT(c.nombre, ' ', c.apellido) AS nombre_cliente, " +
                     "       p.fecha_hora, p.tipo_pedido, p.estado " +
                     "FROM pedido p " +
                     "JOIN empleado e ON p.id_empleado = e.id_empleado " +
                     "JOIN gestion_cliente c ON p.id_cliente = c.id_cliente " +
                     "LEFT JOIN mesa m ON p.id_mesa = m.id_mesa " +
                     "ORDER BY p.id_pedido DESC";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(mapResultSetAPedido(rs));
            }
        }
        return lista;
    }
   
    public List<DetallePedido> obtenerDetallesPorPedido(int idPedido) throws SQLException {
        List<DetallePedido> lista = new ArrayList<>();
        String sql = "SELECT dp.id_detalle, dp.id_pedido, dp.id_producto, pr.nombre AS nombre_producto, " +
                     "       dp.cantidad, dp.precio_unitario_usd, dp.notas " +
                     "FROM detalle_pedido dp " +
                     "JOIN producto pr ON dp.id_producto = pr.id_producto " +
                     "WHERE dp.id_pedido = ?";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, idPedido);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    DetallePedido d = new DetallePedido();
                    d.setIdDetalle(rs.getInt("id_detalle"));
                    d.setIdPedido(rs.getInt("id_pedido"));
                    d.setIdProducto(rs.getInt("id_producto"));
                    d.setNombreProducto(rs.getString("nombre_producto"));
                    d.setCantidad(rs.getInt("cantidad"));
                    d.setPrecioUnitarioUsd(rs.getBigDecimal("precio_unitario_usd"));
                    d.setNotas(rs.getString("notas"));
                    lista.add(d);
                }
            }
        }
        return lista;
    }
   
    public boolean mesaTieneComandaActiva(int idMesa) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pedido " +
                     "WHERE id_mesa = ? AND estado NOT IN ('Entregado', 'Facturado', 'Cancelado')";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, idMesa);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
   
    private Pedido mapResultSetAPedido(ResultSet rs) throws SQLException {
        Pedido p = new Pedido();
        p.setIdPedido(rs.getInt("id_pedido"));
        p.setIdEmpleado(rs.getInt("id_empleado"));
        p.setNombreEmpleado(rs.getString("nombre_empleado"));
        int idMesa = rs.getInt("id_mesa");
        if (!rs.wasNull()) {
            p.setIdMesa(idMesa);
            p.setNumeroMesa(rs.getInt("numero_mesa"));
        } else {
            p.setIdMesa(null);
            p.setNumeroMesa(null);
        }
        p.setIdCliente(rs.getInt("id_cliente"));
        p.setNombreCliente(rs.getString("nombre_cliente"));
        Timestamp ts = rs.getTimestamp("fecha_hora");
        if (ts != null) {
            p.setFechaHora(ts.toLocalDateTime());
        }
        p.setTipoPedido(rs.getString("tipo_pedido"));
        p.setEstado(rs.getString("estado"));
        return p;
    }
    
    
    public int obtenerTotalComandasHoy() {
        String sql = "SELECT COUNT(*) FROM pedido WHERE DATE(fecha_hora) = CURDATE()";
        
        try (Connection con = DatabaseManager.obtenerConexion();
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery()) {
        
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
        System.err.println("Error al obtener total de comandas hoy: " + e.getMessage());
        }
        
        return 0;
    }


    public int obtenerComandasPorEstadoHoy(String estado) {
        String sql = "SELECT COUNT(*) FROM pedido WHERE estado = ? AND DATE(fecha_hora) = CURDATE()";
        
        try (Connection conn = DatabaseManager.obtenerConexion();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
        
            stmt.setString(1, estado); // 1. Asignas el parámetro primero
        
            try (ResultSet rs = stmt.executeQuery()) { // 2. Ejecutas después
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
        System.err.println("Error al contar comandas por estado hoy: " + e.getMessage());
    }
    return 0;
    }
    
  }
