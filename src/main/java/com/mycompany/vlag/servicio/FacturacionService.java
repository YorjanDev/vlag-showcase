package com.mycompany.vlag.servicio;

import com.mycompany.vlag.dao.FacturaDAO;
import com.mycompany.vlag.dao.TasaCambioDAO;
import com.mycompany.vlag.dao.UsuarioDAO;
import com.mycompany.vlag.modelo.ComandaPendiente;
import com.mycompany.vlag.modelo.Factura;
import com.mycompany.vlag.modelo.InformeCierreCaja;
import com.mycompany.vlag.modelo.TasaCambio;
import com.mycompany.vlag.modelo.Usuario;
import com.mycompany.vlag.util.AuditoriaUtil;
import com.mycompany.vlag.util.PasswordUtil;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Servicio de lógica de negocio para facturación y cobros
 */
public class FacturacionService {

    private final FacturaDAO facturaDAO;
    private final TasaCambioDAO tasaCambioDAO;
    private final UsuarioDAO usuarioDAO;

    public static final BigDecimal PORCENTAJE_IVA = new BigDecimal("16.00");

    public FacturacionService() {
        this.facturaDAO = new FacturaDAO();
        this.tasaCambioDAO = new TasaCambioDAO();
        this.usuarioDAO = new UsuarioDAO();
    }

    public FacturacionService(FacturaDAO facturaDAO, TasaCambioDAO tasaCambioDAO, UsuarioDAO usuarioDAO) {
        this.facturaDAO = facturaDAO;
        this.tasaCambioDAO = tasaCambioDAO;
        this.usuarioDAO = usuarioDAO;
    }

    // Emitir factura y procesar pago
    public Factura emitirFactura(int idPedido, BigDecimal subtotalUsd, boolean incluirIva, 
                                 String metodoPago, int idCajero) throws SQLException {
        if (idPedido <= 0) {
            throw new IllegalArgumentException("Debe seleccionar una comanda válida para facturar.");
        }
        if (subtotalUsd == null || subtotalUsd.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El subtotal a facturar debe ser mayor a cero.");
        }
        if (metodoPago == null || metodoPago.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar un método de pago.");
        }

        // Obtener tasa BCV vigente
        TasaCambio tasaVigente = tasaCambioDAO.obtenerTasaVigente();
        if (tasaVigente == null) {
            throw new IllegalStateException("No se puede emitir la factura: no hay ninguna tasa del BCV registrada.");
        }

        // Cálculo de IVA y totales
        BigDecimal totalUsd = subtotalUsd;
        if (incluirIva) {
            BigDecimal montoIva = subtotalUsd.multiply(PORCENTAJE_IVA)
                                             .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            totalUsd = subtotalUsd.add(montoIva);
        }
        totalUsd = totalUsd.setScale(2, RoundingMode.HALF_UP);

        BigDecimal totalBs = totalUsd.multiply(tasaVigente.getValorBsPorUsd())
                                     .setScale(2, RoundingMode.HALF_UP);

        Factura factura = new Factura(idPedido, tasaVigente.getIdTasa(), totalUsd, totalBs, metodoPago);
        factura.setValorTasaBcv(tasaVigente.getValorBsPorUsd());
        factura.setFechaPago(LocalDateTime.now());
        boolean exito = facturaDAO.emitirFactura(factura);

        if (!exito) {
            throw new SQLException("No se pudo completar la emisión de la factura.");
        }

        // Registro de auditoría
        AuditoriaUtil.registrar(
            idCajero, 
            "INFO", 
            "Factura N° " + factura.getIdFactura() + " emitida para la comanda #" + idPedido + 
            " por $" + totalUsd.toPlainString() + " (Bs. " + totalBs.toPlainString() + ") - Método: " + metodoPago
        );

        return factura;
    }

    // Consultar historial de facturas
    public List<Factura> consultarHistorial() throws SQLException {
        return facturaDAO.listarHistorialFacturas();
    }

    // Anular factura con validación de administrador
    public boolean anularFactura(int idFactura, String usuarioAdmin, String claveAdmin, 
                                 String motivoJustificacion) throws SQLException {
        if (motivoJustificacion == null || motivoJustificacion.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar un motivo para anular la factura.");
        }

        // Validar credenciales de administrador
        Usuario admin = usuarioDAO.obtenerPorNombreUsuario(usuarioAdmin);
        if (admin == null) {
            throw new SecurityException("Usuario no encontrado.");
        }

        if (!admin.getRol().equalsIgnoreCase("Administrador") && !admin.getRol().equalsIgnoreCase("admin")) {
            throw new SecurityException("Solo los administradores pueden anular facturas.");
        }

        String hashGuardado = usuarioDAO.obtenerHashContrasena(usuarioAdmin);
        if (hashGuardado == null || !PasswordUtil.verificarContrasena(claveAdmin, hashGuardado)) {
            AuditoriaUtil.registrar(
                admin.getIdEmpleado(), 
                "WARNING", 
                "Intento fallido de anulación para la Factura N° " + idFactura + " (Contraseña incorrecta)"
            );
            throw new SecurityException("Contraseña de Administrador incorrecta.");
        }

        boolean exito = facturaDAO.anularFactura(idFactura);

        if (exito) {
            AuditoriaUtil.registrar(
                admin.getIdEmpleado(), 
                "WARNING", 
                "Factura N° " + idFactura + " ANULADA por " + usuarioAdmin + ". Motivo: " + motivoJustificacion.trim()
            );
        }

        return exito;
    }

    // Cierre de caja e informe diario
    public com.mycompany.vlag.modelo.InformeCierreCaja consolidarCierreCaja(LocalDate fecha, BigDecimal fondoInicialUsd, 
                                                                            int idResponsable) throws SQLException {
        if (fondoInicialUsd == null || fondoInicialUsd.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El fondo inicial de caja no puede ser negativo.");
        }

        Map<String, BigDecimal[]> ventasPorMetodo = facturaDAO.obtenerVentasPorMetodoPago(fecha);

        BigDecimal granTotalVentasUsd = BigDecimal.ZERO;
        BigDecimal granTotalVentasBs = BigDecimal.ZERO;

        for (BigDecimal[] montos : ventasPorMetodo.values()) {
            if (montos[0] != null) granTotalVentasUsd = granTotalVentasUsd.add(montos[0]);
            if (montos[1] != null) granTotalVentasBs = granTotalVentasBs.add(montos[1]);
        }

        BigDecimal ivaEstimadoUsd = granTotalVentasUsd.multiply(PORCENTAJE_IVA)
                                                     .divide(new BigDecimal("116"), 2, RoundingMode.HALF_UP);

        BigDecimal saldoFinalCajaUsd = fondoInicialUsd.add(granTotalVentasUsd);

        List<Factura> facturasDelDia = facturaDAO.obtenerFacturasPorFecha(fecha);

        AuditoriaUtil.registrar(
            idResponsable, 
            "INFO", 
            "Cierre de caja completado para la fecha " + fecha + ". Total Ventas: $" + 
            granTotalVentasUsd.toPlainString() + " (Bs. " + granTotalVentasBs.toPlainString() + ")"
        );

        InformeCierreCaja informe = new InformeCierreCaja(
            fecha, fondoInicialUsd, ventasPorMetodo, 
            granTotalVentasUsd, granTotalVentasBs, ivaEstimadoUsd, saldoFinalCajaUsd
        );
        informe.setFacturasDelDia(facturasDelDia);
        return informe;
    }

    // Obtener platillos de una comanda
    public List<Object[]> obtenerItemsComanda(int idPedido) throws SQLException {
        return facturaDAO.obtenerItemsConsumoPedido(idPedido);
    }

    // Listar comandas pendientes de pago
    public List<ComandaPendiente> listarComandasPendientes() throws SQLException {
        return facturaDAO.listarComandasPendientes();
    }
}
