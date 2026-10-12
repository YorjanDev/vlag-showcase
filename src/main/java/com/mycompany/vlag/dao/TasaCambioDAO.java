package com.mycompany.vlag.dao;

import com.mycompany.vlag.modelo.TasaCambio;
import com.mycompany.vlag.util.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la gestión de tasas de cambio
 */
public class TasaCambioDAO {

    // Obtener la tasa vigente más reciente
    public TasaCambio obtenerTasaVigente() throws SQLException {
        String sql = "SELECT id_tasa, valor_bs_por_usd, fecha_actualizacion " +
                     "FROM tasa_cambio ORDER BY fecha_actualizacion DESC LIMIT 1";

        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                TasaCambio tasa = new TasaCambio();
                tasa.setIdTasa(rs.getInt("id_tasa"));
                tasa.setValorBsPorUsd(rs.getBigDecimal("valor_bs_por_usd"));
                Timestamp timestamp = rs.getTimestamp("fecha_actualizacion");
                if (timestamp != null) {
                    tasa.setFechaActualizacion(timestamp.toLocalDateTime());
                }
                return tasa;
            }
        }
        return null;
    }

    // Insertar nueva tasa de cambio
    public boolean insertarTasa(TasaCambio tasa) throws SQLException {
        String sql = "INSERT INTO tasa_cambio (valor_bs_por_usd, fecha_actualizacion) VALUES (?, NOW())";

        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setBigDecimal(1, tasa.getValorBsPorUsd());

            int filasAfectadas = stmt.executeUpdate();
            if (filasAfectadas > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        tasa.setIdTasa(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    // Listar historial de tasas
    public List<TasaCambio> listarHistorialTasas() throws SQLException {
        List<TasaCambio> lista = new ArrayList<>();
        String sql = "SELECT id_tasa, valor_bs_por_usd, fecha_actualizacion " +
                     "FROM tasa_cambio ORDER BY fecha_actualizacion DESC";

        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                TasaCambio tasa = new TasaCambio();
                tasa.setIdTasa(rs.getInt("id_tasa"));
                tasa.setValorBsPorUsd(rs.getBigDecimal("valor_bs_por_usd"));
                Timestamp timestamp = rs.getTimestamp("fecha_actualizacion");
                if (timestamp != null) {
                    tasa.setFechaActualizacion(timestamp.toLocalDateTime());
                }
                lista.add(tasa);
            }
        }
        return lista;
    }
}
