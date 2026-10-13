/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.servicio;

import java.util.EnumMap;
import java.util.Map;

/**
 * Fuente única de verdad de los permisos por rol del sistema (RBAC).
 * Los valores son fijos y están definidos en Java: la vista solo los
 * refleja en los checkboxes y las futuras reglas de acceso deben
 * consultarse aquí.
 *
 * @author Neyris Añez, José González, Robinson Leon, Yorjan Varela
 */
public final class PermisosRol {

    public enum Permiso {
        PEDIDOS_CREAR("Pedidos", "Crear"),
        PEDIDOS_MODIFICAR("Pedidos", "Modificar"),
        PEDIDOS_ANULAR("Pedidos", "Anular"),
        CAJA_ABRIR("Caja", "Abrir"),
        CAJA_COBRAR("Caja", "Cobrar"),
        CAJA_REPORTES("Caja", "Ver Reportes"),
        INVENTARIO_VER_STOCK("Inventario", "Ver Stock"),
        INVENTARIO_EDITAR("Inventario", "Editar");

        private final String grupo;
        private final String etiqueta;

        Permiso(String grupo, String etiqueta) {
            this.grupo = grupo;
            this.etiqueta = etiqueta;
        }

        public String getGrupo() {
            return grupo;
        }

        public String getEtiqueta() {
            return etiqueta;
        }
    }

    private PermisosRol() {
    }

    /**
     * Devuelve el mapa completo de permisos del rol indicado.
     * Rol desconocido o nulo: todos los permisos en false.
     */
    public static Map<Permiso, Boolean> permisosPorRol(String rol) {
        EnumMap<Permiso, Boolean> permisos = new EnumMap<>(Permiso.class);
        for (Permiso permiso : Permiso.values()) {
            permisos.put(permiso, calcular(permiso, rol));
        }
        return permisos;
    }

    public static boolean tienePermiso(String rol, Permiso permiso) {
        return calcular(permiso, rol);
    }

    private static boolean calcular(Permiso permiso, String rol) {
        if (rol == null || rol.trim().isEmpty()) {
            return false;
        }
        switch (rol.trim().toLowerCase()) {
            case "administrador":
                return true;
            case "mesero":
                return permiso == Permiso.PEDIDOS_CREAR
                        || permiso == Permiso.PEDIDOS_MODIFICAR
                        || permiso == Permiso.INVENTARIO_VER_STOCK;
            case "cajero":
                return permiso == Permiso.CAJA_ABRIR
                        || permiso == Permiso.CAJA_COBRAR
                        || permiso == Permiso.CAJA_REPORTES
                        || permiso == Permiso.INVENTARIO_VER_STOCK;
            case "cocina":
                return permiso == Permiso.PEDIDOS_MODIFICAR
                        || permiso == Permiso.INVENTARIO_VER_STOCK;
            default:
                return false;
        }
    }
}
