package com.mycompany.vlag.servicio;

import com.mycompany.vlag.dao.ReporteFacturaDAO;
import com.mycompany.vlag.modelo.reporte.FacturaDetalleDTO;
import com.mycompany.vlag.modelo.reporte.VentaPorCajeroDTO;
import com.mycompany.vlag.modelo.reporte.VentaPorMetodoPagoDTO;
import com.mycompany.vlag.modelo.reporte.VentaPorProductoDTO;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * Reglas y validaciones para los reportes de facturacion.
 *
 * @author Yorko
 */
public class ReporteFacturaService {

    private final ReporteFacturaDAO dao = new ReporteFacturaDAO();

    public List<FacturaDetalleDTO> obtenerDetallePorFechas(Date desde, Date hasta)
            throws ReglaNegocioException, SQLException {
        validarRango(desde, hasta);
        return dao.obtenerDetallePorFechas(toSqlDate(desde), toSqlDate(hasta));
    }

    public List<VentaPorMetodoPagoDTO> obtenerMetodoPago(Date desde, Date hasta)
            throws ReglaNegocioException, SQLException {
        validarRango(desde, hasta);
        return dao.obtenerResumenMetodoPago(toSqlDate(desde), toSqlDate(hasta));
    }

    public List<VentaPorCajeroDTO> obtenerPorCajero(Date desde, Date hasta)
            throws ReglaNegocioException, SQLException {
        validarRango(desde, hasta);
        return dao.obtenerVentasPorCajero(toSqlDate(desde), toSqlDate(hasta));
    }

    public List<VentaPorProductoDTO> obtenerPorProducto(Date desde, Date hasta)
            throws ReglaNegocioException, SQLException {
        validarRango(desde, hasta);
        return dao.obtenerVentasPorProducto(toSqlDate(desde), toSqlDate(hasta));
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
