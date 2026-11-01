package com.mycompany.vlag.dao;

import com.mycompany.vlag.modelo.Cliente;
import com.mycompany.vlag.util.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    public List<Cliente> listarClientes() {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT id_cliente, nombre, apellido, cedula, direccion, telefono FROM gestion_cliente ORDER BY nombre ASC";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Cliente c = new Cliente();
                c.setIdCliente(rs.getInt("id_cliente"));
                String nom = rs.getString("nombre");
                String ape = rs.getString("apellido");
                String ced = rs.getString("cedula");
                if ("0".equals(ced) || (nom != null && nom.toLowerCase().contains("consumidor"))) {
                    nom = "Cliente";
                    ape = "Rápido";
                    asegurarNombreClienteRapido(c.getIdCliente());
                }
                c.setNombre(nom);
                c.setApellido(ape);
                c.setCedula(ced);
                c.setDireccion(rs.getString("direccion"));
                c.setTelefono(rs.getString("telefono"));
                lista.add(c);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar clientes: " + e.getMessage());
        }
        return lista;
    }

    public Cliente buscarPorCedula(String cedula) throws SQLException {
        if (cedula == null || cedula.trim().isEmpty()) {
            return null;
        }
        String cedulaLimpia = cedula.replaceAll("[^0-9]", "").trim();
        String sql = "SELECT id_cliente, nombre, apellido, cedula, direccion, telefono " +
                     "FROM gestion_cliente " +
                     "WHERE cedula = ? OR cedula = ? OR REPLACE(REPLACE(cedula, 'V-', ''), 'v-', '') = ?";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, cedula.trim());
            stmt.setString(2, !cedulaLimpia.isEmpty() ? cedulaLimpia : cedula.trim());
            stmt.setString(3, !cedulaLimpia.isEmpty() ? cedulaLimpia : cedula.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetACliente(rs);
                }
            }
        }
        return null;
    }

    public boolean crearCliente(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO gestion_cliente (nombre, apellido, cedula, direccion, telefono) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, cliente.getNombre().trim());
            stmt.setString(2, cliente.getApellido() != null ? cliente.getApellido().trim() : "");
            stmt.setString(3, cliente.getCedula() != null ? cliente.getCedula().trim() : "0");
            stmt.setString(4, cliente.getDireccion() != null ? cliente.getDireccion().trim() : "Local");
            stmt.setString(5, cliente.getTelefono() != null ? cliente.getTelefono().trim() : "");
            int filas = stmt.executeUpdate();
            if (filas > 0) {
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        cliente.setIdCliente(keys.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    public boolean actualizarCliente(Cliente cliente) throws SQLException {
        String sql = "UPDATE gestion_cliente SET nombre = ?, apellido = ?, cedula = ?, direccion = ?, telefono = ? WHERE id_cliente = ?";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, cliente.getNombre().trim());
            stmt.setString(2, cliente.getApellido() != null ? cliente.getApellido().trim() : "");
            String cedulaLimpia = cliente.getCedula() != null ? cliente.getCedula().replaceAll("[^0-9]", "").trim() : "0";
            stmt.setString(3, !cedulaLimpia.isEmpty() ? cedulaLimpia : "0");
            stmt.setString(4, cliente.getDireccion() != null && !cliente.getDireccion().trim().isEmpty() ? cliente.getDireccion().trim() : "Local");
            stmt.setString(5, cliente.getTelefono() != null ? cliente.getTelefono().trim() : "");
            stmt.setInt(6, cliente.getIdCliente());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean eliminarCliente(int idCliente) throws SQLException {
        String sql = "DELETE FROM gestion_cliente WHERE id_cliente = ?";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, idCliente);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean tienePedidosAsociados(int idCliente) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pedido WHERE id_cliente = ?";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, idCliente);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean existeCedulaEnOtroCliente(String cedula, int idClienteExcluir) throws SQLException {
        if (cedula == null || cedula.trim().isEmpty() || "0".equals(cedula.trim())) {
            return false;
        }
        String cedulaLimpia = cedula.replaceAll("[^0-9]", "").trim();
        if (cedulaLimpia.isEmpty() || "0".equals(cedulaLimpia)) {
            return false;
        }
        String sql = "SELECT COUNT(*) FROM gestion_cliente WHERE (cedula = ? OR REPLACE(REPLACE(cedula, 'V-', ''), 'v-', '') = ?) AND id_cliente != ?";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, cedulaLimpia);
            stmt.setString(2, cedulaLimpia);
            stmt.setInt(3, idClienteExcluir);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public Cliente buscarPorId(int idCliente) throws SQLException {
        String sql = "SELECT id_cliente, nombre, apellido, cedula, direccion, telefono FROM gestion_cliente WHERE id_cliente = ?";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, idCliente);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetACliente(rs);
                }
            }
        }
        return null;
    }

    public Cliente obtenerOCrearConsumidorFinal() throws SQLException {
        String sqlBuscar = "SELECT id_cliente, nombre, apellido, cedula, direccion, telefono " +
                           "FROM gestion_cliente WHERE cedula = '0' OR nombre LIKE 'Consumidor%' OR nombre LIKE 'Cliente R%' LIMIT 1";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sqlBuscar);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                Cliente c = mapResultSetACliente(rs);
                asegurarNombreClienteRapido(c.getIdCliente());
                return c;
            }
        }
        Cliente consumidor = new Cliente();
        consumidor.setNombre("Cliente");
        consumidor.setApellido("Rápido");
        consumidor.setCedula("0");
        consumidor.setDireccion("Local");
        consumidor.setTelefono("0000");
        if (crearCliente(consumidor)) {
            return consumidor;
        }
        return null;
    }

    private void asegurarNombreClienteRapido(int idCliente) {
        String sql = "UPDATE gestion_cliente SET nombre = 'Cliente', apellido = 'Rápido' WHERE id_cliente = ? AND (nombre != 'Cliente' OR apellido != 'Rápido')";
        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, idCliente);
            stmt.executeUpdate();
        } catch (SQLException ex) {
            // Silencioso
        }
    }

    private Cliente mapResultSetACliente(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        c.setIdCliente(rs.getInt("id_cliente"));
        String nom = rs.getString("nombre");
        String ape = rs.getString("apellido");
        String ced = rs.getString("cedula");
        if ("0".equals(ced) || (nom != null && nom.toLowerCase().contains("consumidor"))) {
            nom = "Cliente";
            ape = "Rápido";
        }
        c.setNombre(nom);
        c.setApellido(ape);
        c.setCedula(ced);
        c.setDireccion(rs.getString("direccion"));
        c.setTelefono(rs.getString("telefono"));
        return c;
    }
}
