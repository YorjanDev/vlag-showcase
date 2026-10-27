package com.mycompany.vlag.servicio;

import com.mycompany.vlag.dao.ProductoDAO;
import com.mycompany.vlag.modelo.Producto;
import com.mycompany.vlag.modelo.TasaCambio;
import com.mycompany.vlag.modelo.Usuario;
import com.mycompany.vlag.util.AuditoriaUtil;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;

/**
 * Reglas de negocio del catálogo de productos (menú): registrar, modificar y
 * eliminar productos, calcular el precio en bolívares con la tasa vigente y
 * dejar trazabilidad en auditoría.
 *
 * @author Yorko
 */
public class ProductoService {

    private static final int CATEGORIA_MIN = 1;
    private static final int CATEGORIA_MAX = 4;

    private final ProductoDAO productoDAO;
    private final TasaCambioService tasaCambioService;

    public ProductoService() {
        this.productoDAO = new ProductoDAO();
        this.tasaCambioService = new TasaCambioService();
    }

    public List<Producto> listarProductos() throws SQLException {
        return productoDAO.listarProductos();
    }

    public Producto obtenerProducto(int idProducto) throws SQLException {
        return productoDAO.obtenerPorId(idProducto);
    }

    /**
     * Registra un nuevo producto del catálogo con estado por defecto 'Activo'.
     * @param producto
     * @param adminSesion
     * @throws com.mycompany.vlag.servicio.ReglaNegocioException
     * @throws java.sql.SQLException
     */
    public void registrarProducto(Producto producto, Usuario adminSesion)
            throws ReglaNegocioException, SQLException {

        validarProducto(producto);

        if (productoDAO.existeNombre(producto.getNombre(), 0)) {
            throw new ReglaNegocioException("Ya existe un producto con ese nombre.");
        }
        if (producto.getEstado() == null || producto.getEstado().trim().isEmpty()) {
            producto.setEstado(Producto.ESTADO_ACTIVO);
        }

        if (!productoDAO.insertarProducto(producto)) {
            throw new ReglaNegocioException("No se pudo registrar el producto. Intente nuevamente.");
        }

        AuditoriaUtil.registrar(
                adminSesion != null ? adminSesion.getIdEmpleado() : 0,
                "INFO",
                "Registro de producto: " + producto.getNombre()
                        + " (categoría: " + producto.getIdCategoria()
                        + ", precio USD: " + producto.getPrecioUsd().toPlainString() 
                        + ", imagen: " + (esVacio(producto.getImagen()) ? "Sin imagen" : "Con imagen") + ")"); 
    
    }

    /**
     * Actualiza los datos del producto seleccionado.
     * @param producto
     * @param adminSesion
     * @throws com.mycompany.vlag.servicio.ReglaNegocioException
     * @throws java.sql.SQLException
     */
    public void modificarProducto(Producto producto, Usuario adminSesion)
            throws ReglaNegocioException, SQLException {

        if (producto == null || producto.getIdProducto() <= 0) {
            throw new ReglaNegocioException("Debe seleccionar un producto de la lista.");
        }

        validarProducto(producto);

        if (productoDAO.existeNombre(producto.getNombre(), producto.getIdProducto())) {
            throw new ReglaNegocioException("Ya existe otro producto con ese nombre.");
        }

        if (!productoDAO.actualizarProducto(producto)) {
            throw new ReglaNegocioException("No se pudieron actualizar los datos. Intente nuevamente.");
        }

        AuditoriaUtil.registrar(
                adminSesion != null ? adminSesion.getIdEmpleado() : 0,
                "INFO",
                "Modificación de producto: " + producto.getNombre()
                        + " (categoría: " + producto.getIdCategoria()
                        + ", precio USD: " + producto.getPrecioUsd().toPlainString()
                        + ", estado: " + producto.getEstado()
                        + ", imagen: " + (esVacio(producto.getImagen()) ? "Sin imagen" : "Con imagen") + ")"); 
    }

    /**
     * Elimina un producto del catálogo. Si el producto ya fue vendido (existe
     * en detalle_pedido) el FK RESTRICT impediría el borrado físico, por lo
     * que se aplica baja lógica (estado 'Inactivo') y se reporta.
     *
     * @return true si el borrado fue físico; false si se desactivó por estar vendido.
     */
    public boolean eliminarProducto(int idProducto, Usuario adminSesion)
            throws ReglaNegocioException, SQLException {

        Producto producto = productoDAO.obtenerPorId(idProducto);
        if (producto == null) {
            throw new ReglaNegocioException("El producto seleccionado ya no existe.");
        }

        boolean eliminadoFisicamente;
        if (productoDAO.estaFacturado(idProducto)) {
            productoDAO.cambiarEstado(idProducto, Producto.ESTADO_INACTIVO);
            eliminadoFisicamente = false;
        } else {
            if (!productoDAO.eliminarProducto(idProducto)) {
                throw new ReglaNegocioException("No se pudo eliminar el producto. Intente nuevamente.");
            }
            eliminadoFisicamente = true;
        }

        AuditoriaUtil.registrar(
                adminSesion != null ? adminSesion.getIdEmpleado() : 0,
                "WARNING",
                (eliminadoFisicamente
                        ? "Eliminación física de producto: "
                        : "Producto vendido desactivado (no eliminado): ")
                        + producto.getNombre()
                        + " (categoría: " + producto.getIdCategoria() + ")");

        return eliminadoFisicamente;
    }

    /**
     * Devuelve el valor vigente de la tasa BCV (Bs por USD), o null si no hay.
     */
    public BigDecimal obtenerTasaVigente() throws SQLException {
        TasaCambio tasa = tasaCambioService.obtenerTasaVigente();
        return (tasa != null) ? tasa.getValorBsPorUsd() : null;
    }

    /**
     * Convierte un monto en USD a bolívares usando la tasa indicada.
     */
    public BigDecimal calcularPrecioVes(BigDecimal precioUsd, BigDecimal tasaBcv) {
        if (precioUsd == null || tasaBcv == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return tasaCambioService.convertirUsdABs(precioUsd, tasaBcv);
    }

    private void validarProducto(Producto producto) throws ReglaNegocioException {
        if (producto == null) {
            throw new ReglaNegocioException("Datos del producto inválidos.");
        }
        if (esVacio(producto.getNombre())) {
            throw new ReglaNegocioException("Debe completar el campo: Nombre.");
        }
        if (esVacio(producto.getDescripcion())) {
            throw new ReglaNegocioException("Debe completar el campo: Descripción.");
        }
        if (producto.getIdCategoria() < CATEGORIA_MIN || producto.getIdCategoria() > CATEGORIA_MAX) {
            throw new ReglaNegocioException("Debe seleccionar una categoría.");
        }
        if (producto.getPrecioUsd() == null || producto.getPrecioUsd().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ReglaNegocioException("El precio en USD debe ser mayor a cero.");
        }
        if (producto.getEstado() == null || producto.getEstado().trim().isEmpty()) {
            throw new ReglaNegocioException("Debe seleccionar el estado del producto.");
        }
    }

    private boolean esVacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }
}
