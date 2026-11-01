package com.mycompany.vlag.util;

import java.awt.Image;
import java.awt.Taskbar;
import java.awt.Window;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ImageIcon;

/**
 * Utilidad centralizada para aplicar el icono oficial de la aplicación (VLAG)
 * en todas las ventanas JFrame y en la barra de tareas de Windows.
 */
public class IconoUtil {

    private static List<Image> ICONOS_APP = null;

    /**
     * Obtiene la lista de iconos en múltiples resoluciones para un renderizado nítido.
     */
    public static synchronized List<Image> obtenerIconosApp() {
        if (ICONOS_APP == null) {
            ICONOS_APP = new ArrayList<>();
            int[] tamanos = {16, 32, 64, 128, 256};
            for (int sz : tamanos) {
                try {
                    URL url = IconoUtil.class.getResource("/com/mycompany/vlag/recursos/AppIcon_" + sz + ".png");
                    if (url != null) {
                        ICONOS_APP.add(new ImageIcon(url).getImage());
                    }
                } catch (Exception ignored) {
                }
            }
            if (ICONOS_APP.isEmpty()) {
                try {
                    URL url = IconoUtil.class.getResource("/com/mycompany/vlag/recursos/AppIcon.png");
                    if (url != null) {
                        ICONOS_APP.add(new ImageIcon(url).getImage());
                    }
                } catch (Exception ignored) {
                }
            }
        }
        return ICONOS_APP;
    }

    /**
     * Obtiene el icono principal de alta resolución.
     */
    public static Image obtenerIconoPrincipal() {
        List<Image> iconos = obtenerIconosApp();
        if (iconos != null && !iconos.isEmpty()) {
            return iconos.get(iconos.size() - 1);
        }
        try {
            URL url = IconoUtil.class.getResource("/com/mycompany/vlag/recursos/AppIcon.png");
            if (url != null) {
                return new ImageIcon(url).getImage();
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    /**
     * Aplica el icono oficial a una ventana y a la barra de tareas de Windows.
     */
    public static void aplicarIcono(Window ventana) {
        if (ventana == null) return;
        List<Image> iconos = obtenerIconosApp();
        if (iconos != null && !iconos.isEmpty()) {
            ventana.setIconImages(iconos);
        } else {
            Image icono = obtenerIconoPrincipal();
            if (icono != null) {
                ventana.setIconImage(icono);
            }
        }

        try {
            if (Taskbar.isTaskbarSupported()) {
                Taskbar taskbar = Taskbar.getTaskbar();
                if (taskbar.isSupported(Taskbar.Feature.ICON_IMAGE)) {
                    Image iconoPrincipal = obtenerIconoPrincipal();
                    if (iconoPrincipal != null) {
                        taskbar.setIconImage(iconoPrincipal);
                    }
                }
            }
        } catch (Throwable ignored) {
            // Entornos sin soporte de Taskbar continúan normalmente
        }
    }
}
