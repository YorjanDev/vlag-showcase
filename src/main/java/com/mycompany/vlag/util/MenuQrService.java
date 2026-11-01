package com.mycompany.vlag.util;

import com.mycompany.vlag.modelo.Producto;
import com.mycompany.vlag.servicio.ProductoService;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Properties;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Genera y guarda el código QR del menú sin modificar la base de datos.
 */
public class MenuQrService {

    private static final String PROPIEDAD_MENU_URL = "qr.menu.url";
    private static final String PROPIEDAD_URL_POR_DEFECTO = "";
    private static final int TAMANO_QR = 320;

    public String obtenerContenidoQr() throws Exception {
        String url = obtenerUrlMenu();
        if (!url.trim().isEmpty()) {
            return url.trim();
        }

        // Alternativa local sin URL publica: menu compacto en texto.
        return generarMenuCompacto();
    }

    public String obtenerUrlMenu() {
        Properties properties = new Properties();

        File archivoExterno = new File("config" + File.separator + "menu-qr.properties");
        try (InputStream flujo = archivoExterno.exists()
                ? new FileInputStream(archivoExterno)
                : getClass().getResourceAsStream("/com/mycompany/vlag/config/menu-qr.properties")) {
            if (flujo != null) {
                properties.load(flujo);
                String url = properties.getProperty(PROPIEDAD_MENU_URL);
                if (url != null && !url.trim().isEmpty()) {
                    return url.trim();
                }
            }
        } catch (IOException ex) {
            // Si no existe configuracion, se usa el valor por defecto.
        }

        return PROPIEDAD_URL_POR_DEFECTO;
    }

    public BufferedImage generarQr() throws WriterException, Exception {
        String contenido = obtenerContenidoQr();
        BitMatrix bitMatrix = new QRCodeWriter().encode(
                contenido,
                BarcodeFormat.QR_CODE,
                TAMANO_QR,
                TAMANO_QR
        );
        return MatrixToImageWriter.toBufferedImage(bitMatrix);
    }

    public static boolean guardarQr(BufferedImage imagen, java.awt.Component parent) throws IOException {
        if (imagen == null) {
            return false;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Archivo PNG (*.png)", "png"));
        fileChooser.setSelectedFile(new File("menu-qr.png"));

        int seleccion = fileChooser.showSaveDialog(parent);
        if (seleccion != JFileChooser.APPROVE_OPTION) {
            return false;
        }

        File destino = fileChooser.getSelectedFile();
        if (!destino.getName().toLowerCase().endsWith(".png")) {
            destino = new File(destino.getAbsolutePath() + ".png");
        }

        boolean guardado = javax.imageio.ImageIO.write(imagen, "PNG", destino);
        if (guardado) {
            JOptionPane.showMessageDialog(parent,
                    "QR guardado en: " + destino.getAbsolutePath(),
                    "QR del menu", JOptionPane.INFORMATION_MESSAGE);
        }
        return guardado;
    }

    private String generarMenuCompacto() throws Exception {
        List<Producto> productos = new ProductoService().listarProductos();
        StringBuilder builder = new StringBuilder();
        builder.append("Menu Vegalia\n");

        boolean alguno = false;
        for (Producto producto : productos) {
            if (!"Activo".equalsIgnoreCase(producto.getEstado())) {
                continue;
            }
            builder.append(producto.getNombre().trim())
                    .append(" - USD ")
                    .append(producto.getPrecioUsd())
                    .append("\n");
            alguno = true;
            if (builder.length() >= 3800) {
                builder.append("...\n");
                break;
            }
        }

        if (!alguno) {
            builder.append("Sin productos disponibles");
        }

        return builder.toString();
    }
}
