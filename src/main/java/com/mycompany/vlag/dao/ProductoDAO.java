/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.dao;

/**
 *
 * @author cj
 */
import com.mycompany.vlag.modelo.Producto;
import com.mycompany.vlag.util.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {
      public List<Producto> listarProductosDisponibles() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT id_producto, id_categoria, nombre, descripcion, precio_usd, estado " +
                     "FROM producto WHERE estado = 'Disponible' ORDER BY nombre ASC";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(mapResultSetAProducto(rs));
            }
        }
        return lista;
    }
   
    public List<Producto> listarTodosLosProductos() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT id_producto, id_categoria, nombre, descripcion, precio_usd, estado " +
                     "FROM producto ORDER BY nombre ASC";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(mapResultSetAProducto(rs));
            }
        }
        return lista;
    }
    
    public Producto obtenerPorId(int idProducto) throws SQLException {
        String sql = "SELECT id_producto, id_categoria, nombre, descripcion, precio_usd, estado " +
                     "FROM producto WHERE id_producto = ?";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, idProducto);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetAProducto(rs);
                }
            }
        }
        return null;
    }
    
    private Producto mapResultSetAProducto(ResultSet rs) throws SQLException {
        Producto producto = new Producto();
        producto.setIdProducto(rs.getInt("id_producto"));
        producto.setIdCategoria(rs.getInt("id_categoria"));
        producto.setNombre(rs.getString("nombre"));
        producto.setDescripcion(rs.getString("descripcion"));
        producto.setPrecioUsd(rs.getBigDecimal("precio_usd")); // Lectura exacta con BigDecimal
        producto.setEstado(rs.getString("estado"));
        return producto;
    }
    
}
