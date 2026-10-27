package com.mycompany.vlag.util;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

/**
 * Utilidades para compilar, llenar y mostrar reportes con JasperReports.
 *
 * @author Yorko
 */
public class JasperUtil {

    private static final String RUTA_REPORTES = "/com/mycompany/vlag/reportes/";

    private JasperUtil() {
    }

    /**
     * Compila un .jrxml del classpath y devuelve el JasperReport listo para usar.
     *
     * @param nombreArchivo nombre del archivo con o sin extension .jrxml
     * @return JasperReport compilado
     * @throws JRException si falla la compilacion
     */
    public static JasperReport compilarReporte(String nombreArchivo) throws JRException {
        String archivo = nombreArchivo.endsWith(".jrxml") ? nombreArchivo : nombreArchivo + ".jrxml";
        String ruta = RUTA_REPORTES + archivo;

        try (InputStream flujo = JasperUtil.class.getResourceAsStream(ruta)) {
            if (flujo == null) {
                throw new JRException("No se encontro el reporte en el classpath: " + ruta);
            }
            return JasperCompileManager.compileReport(flujo);
        } catch (java.io.IOException ex) {
            throw new JRException("Error al leer el reporte: " + ruta, ex);
        }
    }

    /**
     * Llena un reporte compilado con parametros y una lista de DTOs.
     *
     * @param reporte JasperReport compilado
     * @param parametros parametros del reporte (rango de fechas, titulo, etc)
     * @param datos lista de DTOs para el data source
     * @return JasperPrint listo para mostrar/exportar
     * @throws JRException si falla el llenado
     */
    public static JasperPrint llenarReporte(JasperReport reporte,
            Map<String, Object> parametros, List<?> datos) throws JRException {
        return JasperFillManager.fillReport(reporte, parametros,
                new JRBeanCollectionDataSource(datos));
    }

    /**
     * Muestra el reporte en el visor de Jasper en modo no modal.
     *
     * @param print JasperPrint ya llenado
     */
    public static void mostrarVisor(JasperPrint print) {
        JasperViewer viewer = new JasperViewer(print, false);
        viewer.setTitle("Vlag - Reporte");
        viewer.setVisible(true);
    }

    /**
     * Exporta un JasperPrint a un archivo PDF.
     *
     * @param print JasperPrint ya llenado
     * @param rutaArchivo ruta absoluta del archivo .pdf de destino
     * @throws JRException si falla la exportacion
     */
    public static void exportarPdf(JasperPrint print, String rutaArchivo) throws JRException {
        JasperExportManager.exportReportToPdfFile(print, rutaArchivo);
    }
}
