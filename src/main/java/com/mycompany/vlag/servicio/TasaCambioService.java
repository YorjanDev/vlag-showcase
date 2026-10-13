package com.mycompany.vlag.servicio;

import com.mycompany.vlag.dao.TasaCambioDAO;
import com.mycompany.vlag.modelo.TasaCambio;
import com.mycompany.vlag.util.AuditoriaUtil;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;

/**
 * Servicio de lógica de negocio para la tasa de cambio
 */
public class TasaCambioService {

    private final TasaCambioDAO tasaCambioDAO;

    public TasaCambioService() {
        this.tasaCambioDAO = new TasaCambioDAO();
    }

    public TasaCambioService(TasaCambioDAO tasaCambioDAO) {
        this.tasaCambioDAO = tasaCambioDAO;
    }

    // Obtener la tasa de cambio vigente
    public TasaCambio obtenerTasaVigente() throws SQLException {
        return tasaCambioDAO.obtenerTasaVigente();
    }

    // Validar y registrar una nueva tasa oficial
    public TasaCambio actualizarTasa(String textoTasa, int idEmpleado) throws SQLException {
        if (textoTasa == null || textoTasa.trim().isEmpty()) {
            throw new IllegalArgumentException("El valor de la tasa de cambio no puede estar vacío.");
        }

        String textoLimpio = textoTasa.trim().replace(',', '.');

        BigDecimal valorTasa;
        try {
            valorTasa = new BigDecimal(textoLimpio);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El formato ingresado no es un número válido.");
        }

        if (valorTasa.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La tasa de cambio debe ser un valor mayor a cero.");
        }

        valorTasa = valorTasa.setScale(2, RoundingMode.HALF_UP);

        TasaCambio nuevaTasa = new TasaCambio(valorTasa);
        boolean exito = tasaCambioDAO.insertarTasa(nuevaTasa);

        if (!exito) {
            throw new SQLException("No se pudo registrar la tasa de cambio en la base de datos.");
        }

        // Registro en auditoría
        AuditoriaUtil.registrar(
            idEmpleado, 
            "INFO", 
            "Tasa de cambio BCV actualizada a " + valorTasa.toPlainString() + " Bs/USD"
        );

        return nuevaTasa;
    }

    // Convertir USD a Bolívares
    public BigDecimal convertirUsdABs(BigDecimal montoUsd, BigDecimal tasaBcv) {
        if (montoUsd == null || tasaBcv == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return montoUsd.multiply(tasaBcv).setScale(2, RoundingMode.HALF_UP);
    }

    // Convertir Bolívares a USD
    public BigDecimal convertirBsAUsd(BigDecimal montoBs, BigDecimal tasaBcv) {
        if (montoBs == null || tasaBcv == null || tasaBcv.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return montoBs.divide(tasaBcv, 2, RoundingMode.HALF_UP);
    }

    // Historial de tasas registradas
    public List<TasaCambio> listarHistorial() throws SQLException {
        return tasaCambioDAO.listarHistorialTasas();
    }
}
