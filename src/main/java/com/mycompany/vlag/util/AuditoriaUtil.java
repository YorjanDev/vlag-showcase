package com.mycompany.vlag.util;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utilidad para registrar eventos en auditoria.log
 */
public class AuditoriaUtil {

    private static final String RUTA_LOG = "auditoria.log";
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private AuditoriaUtil() {
    }

    public static void registrar(int idEmpleado, String nivel, String accion) {
        String timestamp = LocalDateTime.now().format(FORMATO_FECHA);
        String linea = String.format("[%s] | [%d] | [%s] | %s", timestamp, idEmpleado, nivel, accion);

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(RUTA_LOG, true))) {
            bw.write(linea);
            bw.newLine();
        } catch (IOException e) {
            System.err.println("Error al escribir en " + RUTA_LOG + ": " + e.getMessage());
        }
    }
}
