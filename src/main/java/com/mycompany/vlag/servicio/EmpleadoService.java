/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.servicio;

import com.mycompany.vlag.dao.UsuarioDAO;
import com.mycompany.vlag.modelo.Usuario;
import com.mycompany.vlag.util.AuditoriaUtil;
import com.mycompany.vlag.util.PasswordUtil;
import java.sql.SQLException;
import java.util.List;

/**
 * Reglas de negocio del módulo de Gestión de Empleados:
 * registrar, modificar y eliminar (borrado físico) personal.
 *
 * @author Yorko
 */
public class EmpleadoService {

    private static final String ROL_ADMINISTRADOR = "Administrador";
    private static final String ESTADO_ACTIVO = "Activo";

    private final UsuarioDAO usuarioDAO;

    public EmpleadoService() {
        this.usuarioDAO = new UsuarioDAO();
    }

    public List<Usuario> listarEmpleados() throws SQLException {
        return usuarioDAO.obtenerTodosLosUsuarios();
    }

    public Usuario obtenerEmpleado(int idEmpleado) throws SQLException {
        return usuarioDAO.obtenerPorId(idEmpleado);
    }

    /**
     * Registra un nuevo empleado con credenciales hasheadas (BCrypt) y
     * estado inicial 'Activo'.
     */
    public void registrarEmpleado(Usuario usuario, String clavePlana, Usuario adminSesion)
            throws ReglaNegocioException, SQLException {

        validarCamposObligatorios(usuario, clavePlana, true);

        if (usuarioDAO.existeCedula(usuario.getCedulaEmpleado(), 0)) {
            throw new ReglaNegocioException("La cédula ingresada ya está registrada.");
        }
        if (usuarioDAO.existeNombreUsuario(usuario.getUsuario(), 0)) {
            throw new ReglaNegocioException("El nombre de usuario ya está registrado.");
        }

        usuario.setEstado(ESTADO_ACTIVO);
        String claveHash = PasswordUtil.hashContrasena(clavePlana);

        if (!usuarioDAO.crearUsuario(usuario, claveHash)) {
            throw new ReglaNegocioException("No se pudo registrar el empleado. Intente nuevamente.");
        }

        AuditoriaUtil.registrar(
                adminSesion != null ? adminSesion.getIdEmpleado() : 0,
                "INFO",
                "Registro de empleado: " + usuario.getNombre()
                        + " (usuario: " + usuario.getUsuario()
                        + ", rol: " + usuario.getRol() + ")");
    }

    /**
     * Actualiza los datos del empleado seleccionado. El cambio de rol solo
     * se permite si el usuario en sesión es Administrador. Si {@code nuevaClave}
     * viene vacía, se conserva la contraseña actual.
     */
    public void modificarEmpleado(Usuario usuario, String nuevaClave, Usuario adminSesion)
            throws ReglaNegocioException, SQLException {

        if (usuario == null || usuario.getIdEmpleado() <= 0) {
            throw new ReglaNegocioException("Debe seleccionar un empleado de la lista.");
        }

        validarCamposObligatorios(usuario, null, false);

        Usuario actual = usuarioDAO.obtenerPorId(usuario.getIdEmpleado());
        if (actual == null) {
            throw new ReglaNegocioException("El empleado seleccionado ya no existe.");
        }

        // Al modificar, se conserva el estado actual. Si algun registro historico
        // llego sin estado, se normaliza a Activo en lugar de dejar null.
        usuario.setEstado(actual.getEstado() != null && !actual.getEstado().trim().isEmpty()
                ? actual.getEstado().trim() : "Activo");

        boolean esAdministrador = adminSesion != null
                && ROL_ADMINISTRADOR.equalsIgnoreCase(adminSesion.getRol());

        if (!esAdministrador && !actual.getRol().equalsIgnoreCase(usuario.getRol())) {
            throw new ReglaNegocioException("Solo un Administrador puede modificar el rol del empleado.");
        }

        if (usuarioDAO.existeNombreUsuario(usuario.getUsuario(), usuario.getIdEmpleado())) {
            throw new ReglaNegocioException("El nombre de usuario ya pertenece a otro empleado.");
        }
        if (usuarioDAO.existeCedula(usuario.getCedulaEmpleado(), usuario.getIdEmpleado())) {
            throw new ReglaNegocioException("La cédula ya pertenece a otro empleado.");
        }

        if (!usuarioDAO.actualizarUsuario(usuario)) {
            throw new ReglaNegocioException("No se pudieron actualizar los datos. Intente nuevamente.");
        }

        if (nuevaClave != null && !nuevaClave.trim().isEmpty()) {
            String claveHash = PasswordUtil.hashContrasena(nuevaClave);
            usuarioDAO.actualizarContrasena(usuario.getIdEmpleado(), claveHash);
        }

        AuditoriaUtil.registrar(
                adminSesion != null ? adminSesion.getIdEmpleado() : 0,
                "INFO",
                "Modificación de empleado: " + usuario.getNombre()
                        + " (usuario: " + usuario.getUsuario()
                        + ", rol: " + usuario.getRol() + ")");
    }

    /**
     * Elimina físicamente al empleado indicado (borrado directo según el ERS),
     * impidiendo que el Administrador en sesión elimine su propia cuenta.
     */
    public void eliminarEmpleado(int idObjetivo, Usuario adminSesion)
            throws ReglaNegocioException, SQLException {

        if (adminSesion != null && idObjetivo == adminSesion.getIdEmpleado()) {
            throw new ReglaNegocioException("No puede eliminar su propia cuenta en sesión.");
        }

        Usuario objetivo = usuarioDAO.obtenerPorId(idObjetivo);
        if (objetivo == null) {
            throw new ReglaNegocioException("El empleado seleccionado ya no existe.");
        }

        if (!usuarioDAO.eliminarUsuario(idObjetivo)) {
            throw new ReglaNegocioException("No se pudo eliminar el empleado. Intente nuevamente.");
        }

        AuditoriaUtil.registrar(
                adminSesion != null ? adminSesion.getIdEmpleado() : 0,
                "WARNING",
                "Eliminación física de empleado: " + objetivo.getNombre()
                        + " (usuario: " + objetivo.getUsuario()
                        + ", rol: " + objetivo.getRol() + ")");
    }

    private void validarCamposObligatorios(Usuario usuario, String clavePlana, boolean exigirClave)
            throws ReglaNegocioException {

        if (usuario == null) {
            throw new ReglaNegocioException("Datos inválidos.");
        }
        if (esVacio(usuario.getCedulaEmpleado())) {
            throw new ReglaNegocioException("Debe completar el campo: Cédula.");
        }
        if (esVacio(usuario.getNombre())) {
            throw new ReglaNegocioException("Debe completar el campo: Nombre y apellido.");
        }
        if (esVacio(usuario.getTelefono())) {
            throw new ReglaNegocioException("Debe completar el campo: Teléfono.");
        }
        if (esVacio(usuario.getDireccion())) {
            throw new ReglaNegocioException("Debe completar el campo: Dirección.");
        }
        if (esVacio(usuario.getUsuario())) {
            throw new ReglaNegocioException("Debe completar el campo: Nombre de usuario.");
        }
        if (esVacio(usuario.getRol())) {
            throw new ReglaNegocioException("Debe seleccionar el campo: Rol.");
        }
        if (exigirClave && esVacio(clavePlana)) {
            throw new ReglaNegocioException("Debe completar el campo: Contraseña.");
        }
    }

    private boolean esVacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }
}
