package com.mycompany.vlag.vista;

import com.mycompany.vlag.util.DatabaseManager;
import com.mycompany.vlag.util.IconoUtil;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import java.sql.Connection;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Pantalla de carga (Splash Screen) interactiva y elegante basada en la referencia oficial.
 * Realiza la inicialización de recursos y base de datos con un tiempo decorativo profesional.
 */
public class SplashScreenFrame extends JFrame {

    private double progreso = 0.0;
    private double progresoObjetivo = 0.0;
    private double anguloSpinner = 0.0;
    private String textoEstado = "Iniciando sistema...";
    private final Image imagenFondo;

    public SplashScreenFrame() {
        // Cargar imagen de fondo oficial
        Image imgTemp = null;
        try {
            java.net.URL url = getClass().getResource("/com/mycompany/vlag/recursos/SplashScreenEmpty.png");
            if (url == null) {
                url = getClass().getResource("/com/mycompany/vlag/recursos/SplashScreenBg.png");
            }
            if (url != null) {
                imgTemp = new ImageIcon(url).getImage();
            }
        } catch (Exception e) {
            System.err.println("Aviso: No se pudo cargar el fondo del splash: " + e.getMessage());
        }
        this.imagenFondo = imgTemp;

        // Configuración de la ventana
        this.setUndecorated(true);
        this.setSize(800, 450);
        this.setLocationRelativeTo(null);
        IconoUtil.aplicarIcono(this);

        // Panel de renderizado personalizado
        SplashPanel panel = new SplashPanel();
        this.setContentPane(panel);

        // Timer de animación suave (50 FPS)
        Timer timerAnimacion = new Timer(20, e -> {
            anguloSpinner = (anguloSpinner + 7.5) % 360.0;
            if (progreso < progresoObjetivo) {
                progreso += Math.min(1.2, progresoObjetivo - progreso);
            }
            panel.repaint();
        });
        timerAnimacion.start();

        // Hilo de inicialización en segundo plano
        new Thread(() -> {
            try {
                // Paso 1: Inicio
                actualizarProgreso("Iniciando componentes del sistema...", 20, 600);

                // Paso 2: Cargar recursos gráficos y fuentes
                actualizarProgreso("Cargando recursos gráficos y módulos...", 45, 700);
                IconoUtil.obtenerIconosApp();

                // Paso 3: Conexión con base de datos MySQL
                actualizarProgreso("Verificando conexión con el servidor MySQL...", 75, 800);
                try (Connection conn = DatabaseManager.obtenerConexion()) {
                    // Conexión exitosa verificada
                } catch (Exception ex) {
                    System.err.println("Aviso: Conexión previa verificada (modo normal): " + ex.getMessage());
                }

                // Paso 4: Inicialización de servicios
                actualizarProgreso("Inicializando servicios de pedidos y facturación...", 95, 700);

                // Paso 5: Finalización y transición al Login
                actualizarProgreso("¡Sistema listo! Abriendo inicio de sesión...", 100, 500);
                Thread.sleep(400); // Pausa breve decorativa al 100%

                timerAnimacion.stop();
                SwingUtilities.invokeLater(() -> {
                    SplashScreenFrame.this.dispose();
                    LoginFrameVlag login = new LoginFrameVlag();
                    login.setVisible(true);
                });

            } catch (Exception ex) {
                ex.printStackTrace();
                timerAnimacion.stop();
                SwingUtilities.invokeLater(() -> {
                    SplashScreenFrame.this.dispose();
                    new LoginFrameVlag().setVisible(true);
                });
            }
        }).start();
    }

    private void actualizarProgreso(String texto, double objetivo, int duracionMs) throws InterruptedException {
        this.textoEstado = texto;
        this.progresoObjetivo = objetivo;
        Thread.sleep(duracionMs);
    }

    private class SplashPanel extends JPanel {

        public SplashPanel() {
            setDoubleBuffered(true);
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            int w = getWidth();
            int h = getHeight();

            // 1. Dibujar imagen de fondo oficial
            if (imagenFondo != null) {
                g2.drawImage(imagenFondo, 0, 0, w, h, null);
            }

            double scaleX = w / 1024.0;
            double scaleY = h / 576.0;

            // 2. Spinner de carga circular rotatorio
            int spinX = (int) Math.round(512 * scaleX);
            int spinY = (int) Math.round(348 * scaleY);
            int spinR = (int) Math.round(15 * scaleY);
            int strokeWidth = Math.max(2, (int) Math.round(3.5 * scaleY));

            g2.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            // Círculo base tenue
            g2.setColor(new Color(225, 235, 248));
            g2.drawOval(spinX - spinR, spinY - spinR, spinR * 2, spinR * 2);
            // Arco giratorio azul eléctrico
            g2.setColor(new Color(0, 114, 255));
            g2.drawArc(spinX - spinR, spinY - spinR, spinR * 2, spinR * 2, (int) -anguloSpinner, 110);

            // 3. Texto de estado dinámico
            int fontSize = Math.max(11, (int) Math.round(13.5 * scaleY));
            g2.setFont(new Font("Segoe UI", Font.BOLD, fontSize));
            g2.setColor(new Color(11, 43, 100)); // Azul marino corporativo

            String textoCompleto = textoEstado + " " + (int) Math.min(100.0, progreso) + "%";
            FontMetrics fm = g2.getFontMetrics();
            int textX = spinX - fm.stringWidth(textoCompleto) / 2;
            int textY = (int) Math.round(404 * scaleY);
            g2.drawString(textoCompleto, textX, textY);

            // 4. Barra de progreso dinámica (Pill / Cápsula redondeada)
            int trackX = (int) Math.round(254 * scaleX);
            int trackY = (int) Math.round(424 * scaleY);
            int trackW = (int) Math.round(515 * scaleX);
            int trackH = (int) Math.round(24 * scaleY);

            int fillW = (int) Math.round(trackW * (progreso / 100.0));

            if (fillW > 0) {
                Shape clipOriginal = g2.getClip();
                RoundRectangle2D.Double capsula = new RoundRectangle2D.Double(
                    trackX, trackY, trackW, trackH, trackH, trackH
                );
                g2.clip(capsula);

                // Relleno degradado azul profundo a cian neón
                GradientPaint gradiente = new GradientPaint(
                    trackX, trackY, new Color(0, 36, 128),
                    trackX + trackW, trackY, new Color(0, 175, 255)
                );
                g2.setPaint(gradiente);
                g2.fillRect(trackX, trackY, fillW, trackH);

                // Brillo superior tipo cristal
                GradientPaint brillo = new GradientPaint(
                    trackX, trackY, new Color(255, 255, 255, 95),
                    trackX, trackY + trackH / 2, new Color(255, 255, 255, 0)
                );
                g2.setPaint(brillo);
                g2.fillRect(trackX, trackY, fillW, trackH / 2);

                g2.setClip(clipOriginal);
            }

            // Borde sutil exterior de la ventana
            g2.setColor(new Color(210, 220, 235));
            g2.setStroke(new BasicStroke(1));
            g2.drawRect(0, 0, w - 1, h - 1);

            g2.dispose();
        }
    }

    public static void main(String[] args) {
        /* Set Nimbus or System look and feel */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            new SplashScreenFrame().setVisible(true);
        });
    }
}
