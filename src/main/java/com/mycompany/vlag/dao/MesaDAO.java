/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.dao;

import com.mycompany.vlag.modelo.Mesa;
import com.mycompany.vlag.util.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO para gestión integral de Mesas en Vegalia:
 * Creación, modificación de capacidad libre, eliminación y unión dinámica de mesas.
 * 
 * @author VLAG Team
 */
public class MesaDAO {

    public MesaDAO() {
        asegurarColumnaMesaPadre();
        asegurarMesasIniciales();
    }

    /**
     * Lista únicamente las mesas disponibles (Libres) para asignar en comanda.
     * Si una mesa tiene otras unidas, se entrega la mesa principal con sus mesas
     * secundarias asociadas y su capacidad total calculada.
     */
    public List<Mesa> listarMesasDisponibles() throws SQLException {
        List<Mesa> todas = listarTodasLasMesas();
        List<Mesa> disponibles = new ArrayList<>();
        for (Mesa m : todas) {
            // Solo mesas principales (no hijas) que estén en estado Libre
            if (!m.estaUnidaAotra() && "Libre".equalsIgnoreCase(m.getEstado())) {
                disponibles.add(m);
            }
        }
        return disponibles;
    }
    
    /**
     * Lista todas las mesas del restaurante con su jerarquía de unión cargada.
     */
    public List<Mesa> listarTodasLasMesas() throws SQLException {
        List<Mesa> lista = new ArrayList<>();
        Map<Integer, Mesa> mapa = new HashMap<>();

        String sql = "SELECT id_mesa, numero_mesa, capacidad, estado, codigo_qr, id_mesa_padre " +
                     "FROM mesa ORDER BY numero_mesa ASC";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Mesa m = mapResultSetAMesa(rs);
                lista.add(m);
                mapa.put(m.getIdMesa(), m);
            }
        }

        // Vincular mesas unidas a su mesa principal
        for (Mesa m : lista) {
            if (m.estaUnidaAotra()) {
                Mesa padre = mapa.get(m.getIdMesaPadre());
                if (padre != null) {
                    padre.getMesasUnidas().add(m);
                }
            }
        }

        return lista;
    }
  
    public Mesa obtenerPorId(int idMesa) throws SQLException {
        String sql = "SELECT id_mesa, numero_mesa, capacidad, estado, codigo_qr, id_mesa_padre FROM mesa WHERE id_mesa = ?";
        Mesa mesa = null;
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, idMesa);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    mesa = mapResultSetAMesa(rs);
                }
            }
        }
        if (mesa != null) {
            // Cargar sus mesas unidas si las tiene
            String sqlHijas = "SELECT id_mesa, numero_mesa, capacidad, estado, codigo_qr, id_mesa_padre FROM mesa WHERE id_mesa_padre = ? ORDER BY numero_mesa ASC";
            try (Connection con = DatabaseManager.obtenerConexion();
                 PreparedStatement stmtH = con.prepareStatement(sqlHijas)) {
                stmtH.setInt(1, idMesa);
                try (ResultSet rsH = stmtH.executeQuery()) {
                    while (rsH.next()) {
                        mesa.getMesasUnidas().add(mapResultSetAMesa(rsH));
                    }
                }
            }
        }
        return mesa;
    }

    public boolean crearMesa(Mesa mesa) throws SQLException {
        String sql = "INSERT INTO mesa (numero_mesa, capacidad, estado, id_mesa_padre) VALUES (?, ?, ?, ?)";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, mesa.getNumeroMesa());
            stmt.setInt(2, mesa.getCapacidad() > 0 ? mesa.getCapacidad() : 4);
            stmt.setString(3, mesa.getEstado() != null ? mesa.getEstado() : "Libre");
            if (mesa.getIdMesaPadre() != null && mesa.getIdMesaPadre() > 0) {
                stmt.setInt(4, mesa.getIdMesaPadre());
            } else {
                stmt.setNull(4, java.sql.Types.INTEGER);
            }
            int filas = stmt.executeUpdate();
            if (filas > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        mesa.setIdMesa(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    public boolean actualizarMesa(Mesa mesa) throws SQLException {
        String sql = "UPDATE mesa SET numero_mesa = ?, capacidad = ?, estado = ? WHERE id_mesa = ?";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, mesa.getNumeroMesa());
            stmt.setInt(2, mesa.getCapacidad() > 0 ? mesa.getCapacidad() : 4);
            stmt.setString(3, mesa.getEstado() != null ? mesa.getEstado() : "Libre");
            stmt.setInt(4, mesa.getIdMesa());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean eliminarMesa(int idMesa) throws SQLException {
        // 1. Desvincular cualquier mesa que estuviese unida a esta mesa
        desunirTodasLasMesasDe(idMesa);
        // 2. Si esta mesa estaba unida como secundaria, desvincularla
        desunirMesa(idMesa);

        String sql = "DELETE FROM mesa WHERE id_mesa = ?";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, idMesa);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Une una mesa secundaria a una mesa principal.
     * Ejemplo: Mesa 1 une a Mesa 2 -> Mesa 2 pasa a estado 'Unida' y su padre es Mesa 1.
     * La capacidad disponible de la Mesa 1 pasa a ser la suma de ambas.
     */
    public boolean unirMesas(int idMesaPrincipal, int idMesaSecundaria) throws SQLException {
        if (idMesaPrincipal == idMesaSecundaria) {
            return false;
        }
        String sql = "UPDATE mesa SET id_mesa_padre = ?, estado = 'Unida' WHERE id_mesa = ?";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, idMesaPrincipal);
            stmt.setInt(2, idMesaSecundaria);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Separa/desune una mesa secundaria, dejándola independiente y en estado 'Libre'.
     */
    public boolean desunirMesa(int idMesaSecundaria) throws SQLException {
        String sql = "UPDATE mesa SET id_mesa_padre = NULL, estado = 'Libre' WHERE id_mesa = ?";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, idMesaSecundaria);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Separa todas las mesas secundarias unidas a una mesa principal.
     */
    public boolean desunirTodasLasMesasDe(int idMesaPrincipal) throws SQLException {
        String sql = "UPDATE mesa SET id_mesa_padre = NULL, estado = 'Libre' WHERE id_mesa_padre = ?";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, idMesaPrincipal);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean existeNumeroMesa(int numeroMesa, int idMesaExcluir) throws SQLException {
        String sql = "SELECT COUNT(*) FROM mesa WHERE numero_mesa = ? AND id_mesa != ?";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, numeroMesa);
            stmt.setInt(2, idMesaExcluir);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean tienePedidosAsociados(int idMesa) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pedido WHERE id_mesa = ?";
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
  
    public boolean actualizarEstadoMesa(int idMesa, String nuevoEstado, Connection conn) throws SQLException {
        // Actualizar la mesa principal
        String sql = "UPDATE mesa SET estado = ? WHERE id_mesa = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nuevoEstado);
            stmt.setInt(2, idMesa);
            boolean ok = stmt.executeUpdate() > 0;

            // Si tiene mesas unidas, actualizar el estado de sus hijas para sincronizar
            String estadoHijas = "Ocupada".equalsIgnoreCase(nuevoEstado) ? "Ocupada" : "Unida";
            String sqlHijas = "UPDATE mesa SET estado = ? WHERE id_mesa_padre = ?";
            try (PreparedStatement stmtH = conn.prepareStatement(sqlHijas)) {
                stmtH.setString(1, estadoHijas);
                stmtH.setInt(2, idMesa);
                stmtH.executeUpdate();
            }

            return ok;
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
        try {
            int padre = rs.getInt("id_mesa_padre");
            if (!rs.wasNull()) {
                mesa.setIdMesaPadre(padre);
            }
        } catch (SQLException e) {
            // Columna aún no presente en versiones legacy
        }
        return mesa;
    }
    
    public void asegurarColumnaMesaPadre() {
        String sqlCheck = "SHOW COLUMNS FROM mesa LIKE 'id_mesa_padre'";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sqlCheck);
             ResultSet rs = stmt.executeQuery()) {
            if (!rs.next()) {
                String sqlAlter = "ALTER TABLE mesa ADD COLUMN id_mesa_padre INT DEFAULT NULL";
                try (Statement stmtAlter = con.createStatement()) {
                    stmtAlter.executeUpdate(sqlAlter);
                }
            }
        } catch (SQLException e) {
            // Silencioso o ya existe
        }
    }

    public void asegurarMesasIniciales() {
        String sqlCheck = "SELECT COUNT(*) FROM mesa";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sqlCheck);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next() && rs.getInt(1) == 0) {
                String sqlInsert = "INSERT INTO mesa (numero_mesa, capacidad, estado) VALUES " +
                        "(1, 2, 'Libre'), (2, 2, 'Libre'), (3, 4, 'Libre'), (4, 4, 'Libre'), " +
                        "(5, 4, 'Libre'), (6, 4, 'Libre'), (7, 6, 'Libre'), (8, 6, 'Libre'), " +
                        "(9, 8, 'Libre'), (10, 4, 'Libre')";
                try (PreparedStatement stmtInsert = con.prepareStatement(sqlInsert)) {
                    stmtInsert.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar o inicializar mesas por defecto: " + e.getMessage());
        }
    }
    
    public int contarTotalMesas() {
    String sql = "SELECT COUNT(*) FROM mesa";
    try (Connection con = DatabaseManager.obtenerConexion();
         PreparedStatement stmt = con.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        if (rs.next()) {
            return rs.getInt(1); 
        }
    } catch (SQLException e) {
        System.err.println("Error al contar total de mesas: " + e.getMessage());
    }
    return 0;
}

    public int contarMesasPorEstado(String estado) {
        String sql = "SELECT COUNT(*) FROM mesa WHERE estado = ?";
        
        try (Connection con = DatabaseManager.obtenerConexion();
            PreparedStatement stmt = con.prepareStatement(sql)) {
        
            stmt.setString(1, estado);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al contar mesas por estado: " + e.getMessage());
        }
    return 0;
    }
}
