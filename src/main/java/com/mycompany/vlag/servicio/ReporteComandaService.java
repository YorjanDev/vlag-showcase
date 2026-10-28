package com.mycompany.vlag.servicio;

import com.mycompany.vlag.dao.ReporteComandaDAO;
import com.mycompany.vlag.modelo.reporte.ComandaReporteDTO;
import com.mycompany.vlag.modelo.reporte.ComandaReporteResumenDTO;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * Consultas para el reporte operativo de comandas. No altera la base de datos.
 */
public class ReporteComandaService {

    private final ReporteComandaDAO dao = new ReporteComandaDAO();

    public List<ComandaReporteDTO> obtenerComandasPorFechas(Date desde, Date hasta)
            throws ReglaNegocioException, SQLException {
        validarRango(desde, hasta);
        return dao.obtenerComandasPorFechas(toSqlDate(desde), toSqlDate(hasta));
    }

    public ComandaReporteResumenDTO obtenerResumen(Date desde, Date hasta)
            throws ReglaNegocioException, SQLException {
        validarRango(desde, hasta);
        return dao.obtenerResumen(toSqlDate(desde), toSqlDate(hasta));
    }

    private void validarRango(Date desde, Date hasta) throws ReglaNegocioException {
        if (desde == null || hasta == null) {
            throw new ReglaNegocioException("Debe seleccionar las fechas Desde y Hasta.");
        }
        if (desde.after(hasta)) {
            throw new ReglaNegocioException("La fecha 'Desde' no puede ser posterior a la fecha 'Hasta'.");
        }
    }

    private java.sql.Date toSqlDate(Date fecha) {
        return new java.sql.Date(fecha.getTime());
    }
}
