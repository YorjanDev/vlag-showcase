/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.dao;

/**
 *
 * @author cj
 */
import com.mycompany.vlag.modelo.Mesa;
import com.mycompany.vlag.util.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MesaDAO {
    public List<Mesa> listarMesasDisponibles() throws SQLException {
        List<Mesa> lista = new ArrayList<>();
        String sql = "SELECT id_mesa, numero_mesa, capacidad, estado, codigo_qr " +
                     "FROM mesa WHERE estado = 'Libre' ORDER BY numero_mesa ASC";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(mapResultSetAMesa(rs));
            }
        }
        return lista;
    }
    
    public List<Mesa> listarTodasLasMesas() throws SQLException {
        List<Mesa> lista = new ArrayList<>();
        String sql = "SELECT id_mesa, numero_mesa, capacidad, estado, codigo_qr " +
                     "FROM mesa ORDER BY numero_mesa ASC";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(mapResultSetAMesa(rs));
            }
        }
        return lista;
    }
  
    public Mesa obtenerPorId(int idMesa) throws SQLException {
        String sql = "SELECT id_mesa, numero_mesa, capacidad, estado, codigo_qr FROM mesa WHERE id_mesa = ?";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, idMesa);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetAMesa(rs);
                }
            }
        }
        return null;
    }
  
    public boolean actualizarEstadoMesa(int idMesa, String nuevoEstado, Connection conn) throws SQLException {
        String sql = "UPDATE mesa SET estado = ? WHERE id_mesa = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nuevoEstado);
            stmt.setInt(2, idMesa);
            return stmt.executeUpdate() > 0;
        }
    }
   
    public boolean actualizarEstadoMesa(int idMesa, String nuevoEstado) throws SQLException {
        try (Connection con = DatabaseManager.obtenerConexion()) {
            return actualizarEstadoMesa(idMesa, nuevoEstado, con);
        }
    }
   
    private Mesa mapResultSetAMesa(ResultSet rs) throws SQLException {
        Mesa mesa = new Mesa();
        mesa.setIdMesa(rs.getInt("id_mesa"));
        mesa.setNumeroMesa(rs.getInt("numero_mesa"));
        mesa.setCapacidad(rs.getInt("capacidad"));
        mesa.setEstado(rs.getString("estado"));
        mesa.setCodigoQr(rs.getString("codigo_qr"));
        return mesa;
    }
    
}
