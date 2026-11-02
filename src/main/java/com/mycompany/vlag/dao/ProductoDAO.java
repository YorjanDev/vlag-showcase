/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.dao;

import com.mycompany.vlag.modelo.Producto;
import com.mycompany.vlag.util.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos del catálogo de productos (menú del restaurante).
 * Único lugar del módulo con sentencias SQL.
 *
 * @author Yorko
 */
public class ProductoDAO {

    public List<Producto> listarProductos() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT p.id_producto, p.id_categoria, c.nombre AS nombre_categoria, "
                + "p.nombre, p.descripcion, p.precio_usd, p.estado, p.imagen "
                + "FROM producto p "
                + "JOIN categoria c ON p.id_categoria = c.id_categoria "
                + "ORDER BY c.nombre ASC, p.nombre ASC";

        try (Connection conexion = DatabaseManager.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                lista.add(mapear(resultado));
            }
        }
        return lista;
    }

    public Producto obtenerPorId(int idProducto) throws SQLException {
        String sql = "SELECT p.id_producto, p.id_categoria, c.nombre AS nombre_categoria, "
                + "p.nombre, p.descripcion, p.precio_usd, p.estado, p.imagen "
                + "FROM producto p "
                + "JOIN categoria c ON p.id_categoria = c.id_categoria "
                + "WHERE p.id_producto = ?";

        try (Connection conexion = DatabaseManager.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idProducto);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return mapear(resultado);
                }
            }
        }
        return null;
    }

    public boolean insertarProducto(Producto producto) throws SQLException {
        String sql = "INSERT INTO producto (id_categoria, nombre, descripcion, precio_usd, estado, imagen) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conexion = DatabaseManager.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            sentencia.setInt(1, producto.getIdCategoria());
            sentencia.setString(2, producto.getNombre());
            sentencia.setString(3, producto.getDescripcion());
            sentencia.setBigDecimal(4, producto.getPrecioUsd());
            sentencia.setString(5, producto.getEstado());
            sentencia.setString(6, producto.getImagen());
            
            int filas = sentencia.executeUpdate();
            if (filas > 0) {
                try (ResultSet claves = sentencia.getGeneratedKeys()) {
                    if (claves.next()) {
                        producto.setIdProducto(claves.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    public boolean actualizarProducto(Producto producto) throws SQLException {
        String sql = "UPDATE producto SET id_categoria = ?, nombre = ?, descripcion = ?, "
                + "precio_usd = ?, estado = ?, imagen = ? WHERE id_producto = ?";

        try (Connection conexion = DatabaseManager.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, producto.getIdCategoria());
            sentencia.setString(2, producto.getNombre());
            sentencia.setString(3, producto.getDescripcion());
            sentencia.setBigDecimal(4, producto.getPrecioUsd());
            sentencia.setString(5, producto.getEstado());
            sentencia.setString(6, producto.getImagen());
            sentencia.setInt(7, producto.getIdProducto());

            return sentencia.executeUpdate() > 0;
        }
    }

    public boolean cambiarEstado(int idProducto, String estado) throws SQLException {
        String sql = "UPDATE producto SET estado = ? WHERE id_producto = ?";

        try (Connection conexion = DatabaseManager.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, estado);
            sentencia.setInt(2, idProducto);
            return sentencia.executeUpdate() > 0;
        }
    }

    /**
     * Borrado físico del producto. Puede fallar con SQLException si el
     * producto está referenciado en detalle_pedido (FK RESTRICT); el
     * servicio verifica esa situación antes de llegar aquí.
     *
     * @param idProducto identificador del producto.
     * @return true si se eliminó al menos una fila.
     * @throws SQLException si ocurre un error o hay dependencias.
     */
    public boolean eliminarProducto(int idProducto) throws SQLException {
        String sql = "DELETE FROM producto WHERE id_producto = ?";

        try (Connection conexion = DatabaseManager.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idProducto);
            return sentencia.executeUpdate() > 0;
        }
    }

    public boolean estaFacturado(int idProducto) throws SQLException {
        String sql = "SELECT COUNT(*) FROM detalle_pedido WHERE id_producto = ?";

        try (Connection conexion = DatabaseManager.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idProducto);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean existeNombre(String nombre, int idExcluir) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM producto WHERE nombre = ?");

        if (idExcluir > 0) {
            sql.append(" AND id_producto != ?");
        }

        try (Connection conexion = DatabaseManager.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql.toString())) {

            sentencia.setString(1, nombre);
            if (idExcluir > 0) {
                sentencia.setInt(2, idExcluir);
            }

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt(1) > 0;
                }
            }
        }
        return false;
    }
    public String[] obtenerProductoMasVendidoHoy() {
        String sql = "SELECT p.nombre, SUM(dp.cantidad) as total_vendidos " +
                 "FROM detalle_pedido dp " +
                 "JOIN producto p ON dp.id_producto = p.id_producto " +
                 "JOIN pedido ped ON dp.id_pedido = ped.id_pedido " +
                 "WHERE DATE(ped.fecha_hora) = CURDATE() " +
                 "GROUP BY p.id_producto, p.nombre " +
                 "ORDER BY total_vendidos DESC " +
                 "LIMIT 1";
                 
        try (Connection con = DatabaseManager.obtenerConexion();
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery()) {
        
            if (rs.next()) {
                String nombre = rs.getString("nombre");
                int cantidad = rs.getInt("total_vendidos");
                return new String[]{nombre, String.valueOf(cantidad)};
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener el producto estrella de hoy: " + e.getMessage());
        }
        return new String[]{"Sin ventas hoy", "0"};
    }
    public List<Producto> listarProductosDisponibles() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT p.id_producto, p.id_categoria, c.nombre AS nombre_categoria, "
                + "p.nombre, p.descripcion, p.precio_usd, p.estado, p.imagen "
                + "FROM producto p "
                + "JOIN categoria c ON p.id_categoria = c.id_categoria "
                + "WHERE p.estado = 'Activo' "
                + "ORDER BY p.nombre ASC";
        try (Connection conexion = DatabaseManager.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                lista.add(mapear(resultado));
            }
        }
        return lista;
    }

    private Producto mapear(ResultSet resultado) throws SQLException {
        Producto producto = new Producto();
        producto.setIdProducto(resultado.getInt("id_producto"));
        producto.setIdCategoria(resultado.getInt("id_categoria"));
        producto.setNombreCategoria(resultado.getString("nombre_categoria"));
        producto.setNombre(resultado.getString("nombre"));
        producto.setDescripcion(resultado.getString("descripcion"));
        producto.setPrecioUsd(resultado.getBigDecimal("precio_usd"));
        producto.setEstado(resultado.getString("estado"));
        producto.setImagen(resultado.getString("imagen"));
        
        return producto;
    }
}
