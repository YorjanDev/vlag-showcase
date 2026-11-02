/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.vlag.vista;
import com.mycompany.vlag.modelo.Usuario;
import com.mycompany.vlag.dao.PedidoDAO;
import com.mycompany.vlag.dao.FacturaDAO;
import com.mycompany.vlag.dao.MesaDAO;
import com.mycompany.vlag.dao.ProductoDAO;
import javax.swing.JOptionPane;
import java.awt.Color;

/**
 *
 * @author Yorko
 */


public class DashboardFrame extends javax.swing.JFrame {
    
    private String rolUsuario;
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(DashboardFrame.class.getName());
    private Usuario usuarioActual;
    private GestionEmpleadosPanel panelEmpleados;
    private GestionFacturacionPagos panelFacturacion;
    private GestionMenuPanel panelMenu;
    private GestionComandasPanel panelComandas;
    
    public DashboardFrame(Usuario usuario) {
        this.usuarioActual = usuario;
        System.out.println(">>> Entrando al constructor de DashboardFrame con usuario.");
        
        if (usuario != null) {
            this.rolUsuario = usuario.getRol();
        }
    initComponents(); 
    configurarPanelesYTarjetas();
    inicializarConfiguracionVentana(); 
    configurarEventosBotones();
    cargarEstadisticasDashboard();
}

    /**
     * Creates new form DashboardFrame
     */
    public DashboardFrame() {
        
    }
    
    private void inicializarConfiguracionVentana() {
        aplicarPermisosPorRol(); 
        configurarFecha(); 
        actualizarDatosUsuario();
    
        this.setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
        this.setLocationRelativeTo(null);
        com.mycompany.vlag.util.IconoUtil.aplicarIcono(this);
        this.setTitle("VLAG - Dashboard (" + (this.usuarioActual != null ? this.usuarioActual.getNombre() : "Invitado") + ")");
    }



    private void configurarPanelesYTarjetas() {
    // Registrar Inicio
        PanelVista.add(PanelCardInicio, "CARD_INICIO");
    
    // Registrar Empleados
        panelEmpleados = new GestionEmpleadosPanel(usuarioActual);
        PanelVista.add(panelEmpleados, "CARD_EMPLEADOS");


    // Registro nuevo panel de Facturación y Pagos
        panelFacturacion = new GestionFacturacionPagos();
        PanelVista.add(panelFacturacion, "CARD_FACTURACION");
        
        panelMenu = new GestionMenuPanel(usuarioActual);
        PanelVista.add(panelMenu, "CARD_MENU");

        panelComandas = new GestionComandasPanel(usuarioActual);
        PanelVista.add(panelComandas, "CARD_COMANDAS");

    
    
    // Cálculo de dimensiones de pantalla y barras
        java.awt.Dimension pantalla = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
    
        BarraModulos.setBounds(0, HeaderLogos.getHeight(), BarraModulos.getWidth(), pantalla.height - HeaderLogos.getHeight());
    
        int anchoRestante = pantalla.width - BarraModulos.getWidth();
        HeaderLogos.setBounds(BarraModulos.getWidth(), 0, anchoRestante, HeaderLogos.getHeight());
    
        PanelVista.setBounds(
            BarraModulos.getWidth() + 20, 
            HeaderLogos.getHeight() + 20, 
            anchoRestante - 40, 
            pantalla.height - HeaderLogos.getHeight() - 80);
    }
    
    private void configurarEventosBotones() {
        java.awt.CardLayout cl = (java.awt.CardLayout) PanelVista.getLayout();

        configurarEventoBoton(PanelBtnInicio, TextInicio, () -> {
            cl.show(PanelVista, "CARD_INICIO");
            cargarEstadisticasDashboard();
        });

        configurarEventoBoton(PanelBtnComandas, TextComandas, () -> {
            panelComandas.aplicarPermisosComandas(this.rolUsuario);
            panelComandas.recargarComandas();
            cl.show(PanelVista, "CARD_COMANDAS");
        });

        configurarEventoBoton(PanelBtnMenu, Textmenu, () -> {
            panelMenu.recargar();
            cl.show(PanelVista, "CARD_MENU");
        });

        configurarEventoBoton(PanelBtnEmpleados, TextEmpleados, () -> {
            panelEmpleados.recargar();
            cl.show(PanelVista, "CARD_EMPLEADOS");
        });
    
        configurarEventoBoton(PanelBtnFacturacion, TextFacturacion, () -> {
            cl.show(PanelVista, "CARD_FACTURACION");
        });
   
        configurarEventoBoton(PanelBtnCerrar, TextCerrarSesion, () -> {
            confirmarCierreSesion();
        });
}
   private void configurarFecha() {
    java.time.LocalDate fechaActual = java.time.LocalDate.now();
    java.time.format.DateTimeFormatter formato = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
    FechaHeader.setText(fechaActual.format(formato));
    }
   
    private void actualizarDatosUsuario() {
        if (usuarioActual != null) {
        String nombre = usuarioActual.getNombre();
        String rol = usuarioActual.getRol(); 
        
        UsuarioHeader.setText("  Bienvenido, "+ nombre + " (" + rol + ") ");
        } 
    }
   
   private void configurarEventoBoton(javax.swing.JPanel panel, javax.swing.JLabel label, Runnable accionClick) {
    // Colores 
    java.awt.Color colorNormal = new java.awt.Color(24, 53, 121); // El azul base de fondo
    java.awt.Color colorHover = new java.awt.Color(126, 137, 191);  // El azul claro 

    panel.setBackground(colorNormal);
    panel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    label.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

    java.awt.event.MouseAdapter mouseAdapter = new java.awt.event.MouseAdapter() {
        @Override
        public void mouseEntered(java.awt.event.MouseEvent evt) {
            panel.setBackground(colorHover);
        }

        @Override
        public void mouseExited(java.awt.event.MouseEvent evt) {
            panel.setBackground(colorNormal);
        }

        @Override
        public void mouseClicked(java.awt.event.MouseEvent evt) {
            accionClick.run();
        }
    };

    // Añadimos los escuchas tanto al panel como al texto/icono
    panel.addMouseListener(mouseAdapter);
    label.addMouseListener(mouseAdapter);
}
   
   private void aplicarPermisosPorRol() {
    if (rolUsuario == null) {
        System.out.println("¡ADVERTENCIA: rolUsuario es nulo!");
        return;
    }
    
    String rolLimpio = rolUsuario.trim().toLowerCase();
    int altoBarra = java.awt.Toolkit.getDefaultToolkit().getScreenSize().height - HeaderLogos.getHeight();
    
    if (rolLimpio.equals("empleado") || rolLimpio.equals("mesero")) {
        // Ocultar módulos restrictivos para empleados
        
        PanelBtnEmpleados.setVisible(false);
        PanelBtnFacturacion.setVisible(false);
        // Mostrar exclusivamente Comandas y Menú
        PanelBtnComandas.setVisible(true);
        PanelBtnMenu.setVisible(true);
        PanelBtnCerrar.setVisible(true); 
        PanelBtnInicio.setVisible(true);

        // Reasignarles la posición vertical (Y) para que suban y queden ordenados
        PanelBtnComandas.setBounds(0, 50, 200, 70);
        PanelBtnMenu.setBounds(0, 130, 200, 70);
        PanelBtnCerrar.setBounds(0, 290, 200, 70); 
        
    } else if (rolLimpio.equals("facturacion") || rolLimpio.equals("cajero")) {
        // Solo puede ver Facturación y Menú (Menú en modo lectura)
        PanelBtnComandas.setVisible(false);
        PanelBtnEmpleados.setVisible(false);
                
        PanelBtnInicio.setVisible(true);
        PanelBtnMenu.setVisible(true);
        PanelBtnFacturacion.setVisible(true);
        PanelBtnCerrar.setVisible(true);

        // Organizar posiciones en la barra
        PanelBtnInicio.setBounds(0, 20, 200, 70);
        PanelBtnComandas.setBounds(0, 95, 200, 70);
        PanelBtnMenu.setBounds(0, 170, 200, 70);
        PanelBtnCerrar.setBounds(0, 245, 200, 70);
        java.awt.CardLayout cl = (java.awt.CardLayout) PanelVista.getLayout();
        cl.show(PanelVista, "CARD_FACTURACION");
        
    } else if (rolLimpio.equals("cocina") || rolLimpio.equals("Cocina"))  {
        PanelBtnInicio.setVisible(true);
        PanelBtnComandas.setVisible(true);
        PanelBtnMenu.setVisible(true);
        PanelBtnEmpleados.setVisible(false);
        PanelBtnFacturacion.setVisible(false);
        PanelBtnCerrar.setVisible(true);

        PanelBtnInicio.setBounds(0, 50, 200, 70);
        PanelBtnComandas.setBounds(0, 140, 200, 70);
        PanelBtnMenu.setBounds(0, 230, 200, 80);
        PanelBtnCerrar.setBounds(0, 330, 200, 70);
    } else if (rolLimpio.equals("administrador")) {
        // El Administrador tiene acceso a todo
        PanelBtnInicio.setVisible(true);
        PanelBtnComandas.setVisible(true);
        PanelBtnMenu.setVisible(true);
        PanelBtnEmpleados.setVisible(true);
        PanelBtnFacturacion.setVisible(true);
        PanelBtnCerrar.setVisible(true);

        PanelBtnInicio.setBounds(0, 50, 200, 70);
        PanelBtnComandas.setBounds(0, 140, 200, 70);
        PanelBtnMenu.setBounds(0, 230, 200, 80);
        PanelBtnEmpleados.setBounds(0, 330, 200, 70);
        PanelBtnFacturacion.setBounds(0, 420, 200, 70);
        PanelBtnCerrar.setBounds(0, 540, 200, 70);
    }
    
    
    BarraModulos.revalidate();
    BarraModulos.repaint();
}
   private void confirmarCierreSesion() {
    int confirm = javax.swing.JOptionPane.showConfirmDialog(
        this, 
        "¿Estás seguro de que quieres cerrar sesión?",
        "Confirmar Cierre de Sesión",
        javax.swing.JOptionPane.YES_NO_OPTION,
        javax.swing.JOptionPane.QUESTION_MESSAGE
    );
    
    if (confirm == javax.swing.JOptionPane.YES_OPTION) {
        // Volver a la ventana de Login
        LoginFrameVlag login = new LoginFrameVlag();
        login.setVisible(true);
        
        this.dispose();
    }
}
   
 public void cargarEstadisticasDashboard() {
    try {
        PedidoDAO pedidoDao = new PedidoDAO();
        FacturaDAO factDao = new FacturaDAO();
        MesaDAO mesaDao = new MesaDAO();

        int totalHoy = pedidoDao.obtenerTotalComandasHoy();
        int pendientesHoy = pedidoDao.obtenerComandasPorEstadoHoy("Pendiente");
        int completadasHoy = pedidoDao.obtenerComandasPorEstadoHoy("Cancelado");
        double totalIngresosHoy = factDao.obtenerIngresosHoy();
        double totalIngresosAyer = factDao.obtenerIngresosAyer();

        TextTotalComandas.setText(String.valueOf(totalHoy));
        TextPendientes.setText(String.valueOf(pendientesHoy));
        TextCompletas.setText(String.valueOf(completadasHoy));
        
        TextTotalIngresos.setText("$ " + String.format("%.2f", totalIngresosHoy));

        if (totalIngresosAyer == 0) {
            if (totalIngresosHoy > 0) {
            LblEstadistica.setText("+100% vs. ayer (Primeras ventas)");
            } else {
            LblEstadistica.setText("Sin ventas registradas ayer");
            }
        } else {
        
            double diferenciaPorcentaje = ((totalIngresosHoy - totalIngresosAyer) / totalIngresosAyer) * 100;
    
            if (diferenciaPorcentaje >= 0) {
                LblEstadistica.setText("+" + String.format("%.1f", diferenciaPorcentaje) + "% vs. ayer");
                LblEstadistica.setForeground(new java.awt.Color(40, 167, 69)); 
            } else {
        
                LblEstadistica.setText(String.format("%.1f", diferenciaPorcentaje) + "% vs. ayer");
                LblEstadistica.setForeground(new java.awt.Color(220, 53, 69)); 
            }
        }
        
        int totalMesasDinamicas = mesaDao.contarTotalMesas();
        int ocupadas = mesaDao.contarMesasPorEstado("Ocupada");
        int libres = mesaDao.contarMesasPorEstado("Libre");

        int porcentajeOcupacion = (totalMesasDinamicas > 0) ? (ocupadas * 100) / totalMesasDinamicas : 0;
        int porcentajeLibres = 100 - porcentajeOcupacion;
        
        TotalMesasOcupadas.setText(ocupadas + " Ocupadas (" + porcentajeOcupacion + "%)");
        TotalMesasDisponibles.setText(libres + " Libres (" + porcentajeLibres + "%)");
        
        int anchoMaximoBarra = 310; 
        int anchoOcupadas = (totalMesasDinamicas > 0) ? (int) ((double) ocupadas / totalMesasDinamicas * anchoMaximoBarra) : 0;
        int anchoLibres = anchoMaximoBarra - anchoOcupadas;

        PanelBarraOcupadas.setPreferredSize(new java.awt.Dimension(anchoOcupadas, 30));
        PanelBarraLibres.setPreferredSize(new java.awt.Dimension(anchoLibres, 30));

        PanelBarraOcupadas.revalidate();
        PanelBarraLibres.revalidate();
        
        ProductoDAO productoDao = new ProductoDAO();
    String[] productoEstrella = productoDao.obtenerProductoMasVendidoHoy();
    
    String nombreProducto = productoEstrella[0];
    String cantidadVendida = productoEstrella[1];

    TextProductoVendido.setText(nombreProducto + " (" + cantidadVendida + " un.)");
    } catch (Exception e) {
        System.err.println("Error al actualizar las estadísticas del día: " + e.getMessage());
    }
}
   
   
   
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jEditorPane1 = new javax.swing.JEditorPane();
        FondoDashboard = new javax.swing.JPanel();
        BarraModulos = new javax.swing.JPanel();
        PanelBtnInicio = new javax.swing.JPanel();
        TextInicio = new javax.swing.JLabel();
        PanelBtnComandas = new javax.swing.JPanel();
        TextComandas = new javax.swing.JLabel();
        PanelBtnMenu = new javax.swing.JPanel();
        Textmenu = new javax.swing.JLabel();
        PanelBtnEmpleados = new javax.swing.JPanel();
        TextEmpleados = new javax.swing.JLabel();
        PanelBtnFacturacion = new javax.swing.JPanel();
        TextFacturacion = new javax.swing.JLabel();
        PanelBtnCerrar = new javax.swing.JPanel();
        TextCerrarSesion = new javax.swing.JLabel();
        HeaderLogos = new javax.swing.JPanel();
        LogoHeader = new javax.swing.JLabel();
        TituloEmpresa = new javax.swing.JLabel();
        FechaHeader = new javax.swing.JLabel();
        UsuarioHeader = new javax.swing.JLabel();
        PanelVista = new javax.swing.JPanel();
        PanelCardInicio = new javax.swing.JPanel();
        PanelEstadoComandas = new javax.swing.JPanel();
        EncabezadoPanel = new javax.swing.JLabel();
        TextTotalComandas = new javax.swing.JLabel();
        TextTotalProcesado = new javax.swing.JLabel();
        TextCompletas = new javax.swing.JLabel();
        TextPendientes = new javax.swing.JLabel();
        LblCompletadas = new javax.swing.JLabel();
        LblPendientes = new javax.swing.JLabel();
        PanelEstadoMesas = new javax.swing.JPanel();
        EncabezadoMesas = new javax.swing.JLabel();
        TotalMesasOcupadas = new javax.swing.JLabel();
        PanelBarraContenedor = new javax.swing.JPanel();
        PanelBarraOcupadas = new javax.swing.JPanel();
        PanelBarraLibres = new javax.swing.JPanel();
        TotalMesasDisponibles = new javax.swing.JLabel();
        PanelEstadoIngresos = new javax.swing.JPanel();
        TextTotalIngresos = new javax.swing.JLabel();
        EncabezadoIngresos = new javax.swing.JLabel();
        LblEstadistica = new javax.swing.JLabel();
        PanelEstadoProducto = new javax.swing.JPanel();
        TextProductoVendido = new javax.swing.JLabel();
        EncabezadoProducto = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();

        jScrollPane1.setViewportView(jEditorPane1);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        FondoDashboard.setBackground(new java.awt.Color(241, 245, 248));
        FondoDashboard.setToolTipText("");
        FondoDashboard.setPreferredSize(new java.awt.Dimension(1200, 750));
        FondoDashboard.setLayout(new java.awt.BorderLayout());

        BarraModulos.setBackground(new java.awt.Color(24, 53, 121));
        BarraModulos.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        BarraModulos.setPreferredSize(new java.awt.Dimension(240, 0));

        PanelBtnInicio.setBackground(new java.awt.Color(24, 53, 121));
        PanelBtnInicio.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        PanelBtnInicio.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                PanelBtnInicioMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                PanelBtnInicioMouseExited(evt);
            }
        });
        PanelBtnInicio.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        TextInicio.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        TextInicio.setForeground(new java.awt.Color(255, 255, 255));
        TextInicio.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        TextInicio.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/Inicio.png"))); // NOI18N
        TextInicio.setText(" Inicio");
        TextInicio.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                TextInicioMouseEntered(evt);
            }
        });
        PanelBtnInicio.add(TextInicio, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 20, 154, -1));

        PanelBtnComandas.setBackground(new java.awt.Color(24, 53, 121));
        PanelBtnComandas.setForeground(new java.awt.Color(255, 255, 255));
        PanelBtnComandas.setFont(new java.awt.Font("SansSerif", 0, 24)); // NOI18N

        TextComandas.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        TextComandas.setForeground(new java.awt.Color(255, 255, 255));
        TextComandas.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        TextComandas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/Comanda.png"))); // NOI18N
        TextComandas.setText("Comandas");
        TextComandas.setAutoscrolls(true);

        javax.swing.GroupLayout PanelBtnComandasLayout = new javax.swing.GroupLayout(PanelBtnComandas);
        PanelBtnComandas.setLayout(PanelBtnComandasLayout);
        PanelBtnComandasLayout.setHorizontalGroup(
            PanelBtnComandasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelBtnComandasLayout.createSequentialGroup()
                .addComponent(TextComandas, javax.swing.GroupLayout.PREFERRED_SIZE, 238, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 2, Short.MAX_VALUE))
        );
        PanelBtnComandasLayout.setVerticalGroup(
            PanelBtnComandasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelBtnComandasLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(TextComandas, javax.swing.GroupLayout.DEFAULT_SIZE, 68, Short.MAX_VALUE)
                .addContainerGap())
        );

        PanelBtnMenu.setBackground(new java.awt.Color(24, 53, 121));
        PanelBtnMenu.setMaximumSize(new java.awt.Dimension(186, 32));
        PanelBtnMenu.setMinimumSize(new java.awt.Dimension(186, 32));
        PanelBtnMenu.setPreferredSize(new java.awt.Dimension(200, 44));

        Textmenu.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        Textmenu.setForeground(new java.awt.Color(255, 255, 255));
        Textmenu.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        Textmenu.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/Menu.png"))); // NOI18N
        Textmenu.setText(" Menú");

        javax.swing.GroupLayout PanelBtnMenuLayout = new javax.swing.GroupLayout(PanelBtnMenu);
        PanelBtnMenu.setLayout(PanelBtnMenuLayout);
        PanelBtnMenuLayout.setHorizontalGroup(
            PanelBtnMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelBtnMenuLayout.createSequentialGroup()
                .addGap(0, 32, Short.MAX_VALUE)
                .addComponent(Textmenu, javax.swing.GroupLayout.PREFERRED_SIZE, 208, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        PanelBtnMenuLayout.setVerticalGroup(
            PanelBtnMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelBtnMenuLayout.createSequentialGroup()
                .addComponent(Textmenu, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 24, Short.MAX_VALUE))
        );

        PanelBtnEmpleados.setBackground(new java.awt.Color(24, 53, 121));

        TextEmpleados.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        TextEmpleados.setForeground(new java.awt.Color(255, 255, 255));
        TextEmpleados.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        TextEmpleados.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/Empleado.png"))); // NOI18N
        TextEmpleados.setText("Empleados");

        javax.swing.GroupLayout PanelBtnEmpleadosLayout = new javax.swing.GroupLayout(PanelBtnEmpleados);
        PanelBtnEmpleados.setLayout(PanelBtnEmpleadosLayout);
        PanelBtnEmpleadosLayout.setHorizontalGroup(
            PanelBtnEmpleadosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(TextEmpleados, javax.swing.GroupLayout.DEFAULT_SIZE, 240, Short.MAX_VALUE)
        );
        PanelBtnEmpleadosLayout.setVerticalGroup(
            PanelBtnEmpleadosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelBtnEmpleadosLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(TextEmpleados, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(26, Short.MAX_VALUE))
        );

        PanelBtnFacturacion.setBackground(new java.awt.Color(24, 53, 121));

        TextFacturacion.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        TextFacturacion.setForeground(new java.awt.Color(255, 255, 255));
        TextFacturacion.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        TextFacturacion.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/Facturacion.png"))); // NOI18N
        TextFacturacion.setText("Facturación");

        javax.swing.GroupLayout PanelBtnFacturacionLayout = new javax.swing.GroupLayout(PanelBtnFacturacion);
        PanelBtnFacturacion.setLayout(PanelBtnFacturacionLayout);
        PanelBtnFacturacionLayout.setHorizontalGroup(
            PanelBtnFacturacionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(TextFacturacion, javax.swing.GroupLayout.DEFAULT_SIZE, 240, Short.MAX_VALUE)
        );
        PanelBtnFacturacionLayout.setVerticalGroup(
            PanelBtnFacturacionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelBtnFacturacionLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(TextFacturacion)
                .addContainerGap(24, Short.MAX_VALUE))
        );

        PanelBtnCerrar.setBackground(new java.awt.Color(24, 53, 121));

        TextCerrarSesion.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        TextCerrarSesion.setForeground(new java.awt.Color(255, 255, 255));
        TextCerrarSesion.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        TextCerrarSesion.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/CerrarSesion.png"))); // NOI18N
        TextCerrarSesion.setText("Cerrar Sesión");

        javax.swing.GroupLayout PanelBtnCerrarLayout = new javax.swing.GroupLayout(PanelBtnCerrar);
        PanelBtnCerrar.setLayout(PanelBtnCerrarLayout);
        PanelBtnCerrarLayout.setHorizontalGroup(
            PanelBtnCerrarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelBtnCerrarLayout.createSequentialGroup()
                .addComponent(TextCerrarSesion, javax.swing.GroupLayout.PREFERRED_SIZE, 233, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 7, Short.MAX_VALUE))
        );
        PanelBtnCerrarLayout.setVerticalGroup(
            PanelBtnCerrarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelBtnCerrarLayout.createSequentialGroup()
                .addContainerGap(14, Short.MAX_VALUE)
                .addComponent(TextCerrarSesion, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout BarraModulosLayout = new javax.swing.GroupLayout(BarraModulos);
        BarraModulos.setLayout(BarraModulosLayout);
        BarraModulosLayout.setHorizontalGroup(
            BarraModulosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(PanelBtnInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(PanelBtnComandas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(PanelBtnMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(PanelBtnEmpleados, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(PanelBtnFacturacion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(PanelBtnCerrar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        BarraModulosLayout.setVerticalGroup(
            BarraModulosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(BarraModulosLayout.createSequentialGroup()
                .addGap(38, 38, 38)
                .addComponent(PanelBtnInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(PanelBtnComandas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(PanelBtnMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(PanelBtnEmpleados, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(PanelBtnFacturacion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addComponent(PanelBtnCerrar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        PanelBtnMenu.getAccessibleContext().setAccessibleName("");

        FondoDashboard.add(BarraModulos, java.awt.BorderLayout.LINE_START);
        BarraModulos.getAccessibleContext().setAccessibleName("");

        HeaderLogos.setBackground(new java.awt.Color(244, 251, 250));
        HeaderLogos.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        HeaderLogos.setToolTipText("");

        LogoHeader.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/LogoHeader.png"))); // NOI18N
        LogoHeader.setText("jLabel1");

        TituloEmpresa.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        TituloEmpresa.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        TituloEmpresa.setText("VEGALIA, C.A");

        FechaHeader.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        FechaHeader.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        FechaHeader.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/CalendarIcon.png"))); // NOI18N
        FechaHeader.setText("  Fecha");

        UsuarioHeader.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        UsuarioHeader.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        UsuarioHeader.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/UserAdm.png"))); // NOI18N
        UsuarioHeader.setText("     nombre (rol)");
        UsuarioHeader.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                UsuarioHeaderMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout HeaderLogosLayout = new javax.swing.GroupLayout(HeaderLogos);
        HeaderLogos.setLayout(HeaderLogosLayout);
        HeaderLogosLayout.setHorizontalGroup(
            HeaderLogosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(HeaderLogosLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(LogoHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 251, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(TituloEmpresa, javax.swing.GroupLayout.PREFERRED_SIZE, 316, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(33, 33, 33)
                .addComponent(FechaHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 247, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(UsuarioHeader, javax.swing.GroupLayout.DEFAULT_SIZE, 437, Short.MAX_VALUE)
                .addContainerGap())
        );
        HeaderLogosLayout.setVerticalGroup(
            HeaderLogosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, HeaderLogosLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(LogoHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(HeaderLogosLayout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(HeaderLogosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(HeaderLogosLayout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addComponent(TituloEmpresa))
                    .addGroup(HeaderLogosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(UsuarioHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(FechaHeader)))
                .addContainerGap())
        );

        FondoDashboard.add(HeaderLogos, java.awt.BorderLayout.NORTH);

        PanelVista.setBackground(new java.awt.Color(255, 255, 255));
        PanelVista.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        PanelVista.setLayout(new java.awt.CardLayout());

        PanelCardInicio.setBackground(new java.awt.Color(255, 255, 255));

        PanelEstadoComandas.setBackground(new java.awt.Color(255, 255, 255));
        PanelEstadoComandas.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204), 2));
        PanelEstadoComandas.setRequestFocusEnabled(false);

        EncabezadoPanel.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        EncabezadoPanel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        EncabezadoPanel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/EstadoComandas.png"))); // NOI18N
        EncabezadoPanel.setText("   Comandas de Hoy");
        EncabezadoPanel.setToolTipText("");

        TextTotalComandas.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        TextTotalComandas.setForeground(new java.awt.Color(51, 106, 180));
        TextTotalComandas.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        TextTotalComandas.setText("Cargando...");

        TextTotalProcesado.setFont(new java.awt.Font("Segoe UI", 0, 22)); // NOI18N
        TextTotalProcesado.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        TextTotalProcesado.setText("Total Procesado");

        TextCompletas.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        TextCompletas.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        TextCompletas.setText("0");
        TextCompletas.setToolTipText("");

        TextPendientes.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        TextPendientes.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        TextPendientes.setText("0");

        LblCompletadas.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        LblCompletadas.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LblCompletadas.setText("Completadas");

        LblPendientes.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        LblPendientes.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LblPendientes.setText("En Proceso");

        javax.swing.GroupLayout PanelEstadoComandasLayout = new javax.swing.GroupLayout(PanelEstadoComandas);
        PanelEstadoComandas.setLayout(PanelEstadoComandasLayout);
        PanelEstadoComandasLayout.setHorizontalGroup(
            PanelEstadoComandasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelEstadoComandasLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(TextTotalProcesado, javax.swing.GroupLayout.PREFERRED_SIZE, 212, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(72, 72, 72))
            .addGroup(PanelEstadoComandasLayout.createSequentialGroup()
                .addGroup(PanelEstadoComandasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(EncabezadoPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 359, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(PanelEstadoComandasLayout.createSequentialGroup()
                        .addGap(103, 103, 103)
                        .addGroup(PanelEstadoComandasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(TextCompletas, javax.swing.GroupLayout.DEFAULT_SIZE, 36, Short.MAX_VALUE)
                            .addComponent(TextPendientes, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(PanelEstadoComandasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(LblCompletadas, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(LblPendientes, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelEstadoComandasLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(TextTotalComandas, javax.swing.GroupLayout.PREFERRED_SIZE, 291, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(15, 15, 15)))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        PanelEstadoComandasLayout.setVerticalGroup(
            PanelEstadoComandasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelEstadoComandasLayout.createSequentialGroup()
                .addComponent(EncabezadoPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 82, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(TextTotalComandas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(TextTotalProcesado)
                .addGap(18, 18, 18)
                .addGroup(PanelEstadoComandasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(TextCompletas, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(LblCompletadas))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(PanelEstadoComandasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(TextPendientes)
                    .addComponent(LblPendientes))
                .addContainerGap(19, Short.MAX_VALUE))
        );

        PanelEstadoMesas.setBackground(new java.awt.Color(255, 255, 255));
        PanelEstadoMesas.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(204, 204, 204), 2, true));
        PanelEstadoMesas.setRequestFocusEnabled(false);

        EncabezadoMesas.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        EncabezadoMesas.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        EncabezadoMesas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/EstadoMesas.png"))); // NOI18N
        EncabezadoMesas.setText("   Estado de Mesas");

        TotalMesasOcupadas.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        TotalMesasOcupadas.setForeground(new java.awt.Color(199, 27, 27));
        TotalMesasOcupadas.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        TotalMesasOcupadas.setText("Cargando...");

        PanelBarraContenedor.setBackground(new java.awt.Color(255, 255, 255));

        PanelBarraOcupadas.setBackground(new java.awt.Color(199, 27, 27));
        PanelBarraOcupadas.setForeground(new java.awt.Color(24, 138, 27));
        PanelBarraOcupadas.setToolTipText("");

        javax.swing.GroupLayout PanelBarraOcupadasLayout = new javax.swing.GroupLayout(PanelBarraOcupadas);
        PanelBarraOcupadas.setLayout(PanelBarraOcupadasLayout);
        PanelBarraOcupadasLayout.setHorizontalGroup(
            PanelBarraOcupadasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 154, Short.MAX_VALUE)
        );
        PanelBarraOcupadasLayout.setVerticalGroup(
            PanelBarraOcupadasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 43, Short.MAX_VALUE)
        );

        PanelBarraLibres.setBackground(new java.awt.Color(24, 138, 27));
        PanelBarraLibres.setToolTipText("");

        javax.swing.GroupLayout PanelBarraLibresLayout = new javax.swing.GroupLayout(PanelBarraLibres);
        PanelBarraLibres.setLayout(PanelBarraLibresLayout);
        PanelBarraLibresLayout.setHorizontalGroup(
            PanelBarraLibresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 144, Short.MAX_VALUE)
        );
        PanelBarraLibresLayout.setVerticalGroup(
            PanelBarraLibresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout PanelBarraContenedorLayout = new javax.swing.GroupLayout(PanelBarraContenedor);
        PanelBarraContenedor.setLayout(PanelBarraContenedorLayout);
        PanelBarraContenedorLayout.setHorizontalGroup(
            PanelBarraContenedorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelBarraContenedorLayout.createSequentialGroup()
                .addComponent(PanelBarraOcupadas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(PanelBarraLibres, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        PanelBarraContenedorLayout.setVerticalGroup(
            PanelBarraContenedorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(PanelBarraOcupadas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(PanelBarraLibres, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        TotalMesasDisponibles.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        TotalMesasDisponibles.setForeground(new java.awt.Color(24, 138, 27));
        TotalMesasDisponibles.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        TotalMesasDisponibles.setText("Cargando...");

        javax.swing.GroupLayout PanelEstadoMesasLayout = new javax.swing.GroupLayout(PanelEstadoMesas);
        PanelEstadoMesas.setLayout(PanelEstadoMesasLayout);
        PanelEstadoMesasLayout.setHorizontalGroup(
            PanelEstadoMesasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelEstadoMesasLayout.createSequentialGroup()
                .addGroup(PanelEstadoMesasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(EncabezadoMesas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(PanelEstadoMesasLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(PanelEstadoMesasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(TotalMesasOcupadas, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(TotalMesasDisponibles, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap())
            .addGroup(PanelEstadoMesasLayout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(PanelBarraContenedor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        PanelEstadoMesasLayout.setVerticalGroup(
            PanelEstadoMesasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelEstadoMesasLayout.createSequentialGroup()
                .addComponent(EncabezadoMesas, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29)
                .addComponent(PanelBarraContenedor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(TotalMesasOcupadas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(TotalMesasDisponibles)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        PanelEstadoIngresos.setBackground(new java.awt.Color(255, 255, 255));
        PanelEstadoIngresos.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204), 2));
        PanelEstadoIngresos.setMinimumSize(new java.awt.Dimension(0, 0));
        PanelEstadoIngresos.setPreferredSize(new java.awt.Dimension(361, 267));

        TextTotalIngresos.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        TextTotalIngresos.setForeground(new java.awt.Color(51, 106, 180));
        TextTotalIngresos.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        TextTotalIngresos.setText("Cargando...");

        EncabezadoIngresos.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        EncabezadoIngresos.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        EncabezadoIngresos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/EstadoIngresos.png"))); // NOI18N
        EncabezadoIngresos.setText("Total Ingresos Hoy (USD)");

        LblEstadistica.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        LblEstadistica.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        LblEstadistica.setText("Cargando...");

        javax.swing.GroupLayout PanelEstadoIngresosLayout = new javax.swing.GroupLayout(PanelEstadoIngresos);
        PanelEstadoIngresos.setLayout(PanelEstadoIngresosLayout);
        PanelEstadoIngresosLayout.setHorizontalGroup(
            PanelEstadoIngresosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(EncabezadoIngresos, javax.swing.GroupLayout.DEFAULT_SIZE, 370, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelEstadoIngresosLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(PanelEstadoIngresosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelEstadoIngresosLayout.createSequentialGroup()
                        .addComponent(TextTotalIngresos, javax.swing.GroupLayout.PREFERRED_SIZE, 209, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(73, 73, 73))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelEstadoIngresosLayout.createSequentialGroup()
                        .addComponent(LblEstadistica, javax.swing.GroupLayout.PREFERRED_SIZE, 164, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(103, 103, 103))))
        );
        PanelEstadoIngresosLayout.setVerticalGroup(
            PanelEstadoIngresosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelEstadoIngresosLayout.createSequentialGroup()
                .addComponent(EncabezadoIngresos, javax.swing.GroupLayout.PREFERRED_SIZE, 76, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(TextTotalIngresos, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(LblEstadistica)
                .addContainerGap(69, Short.MAX_VALUE))
        );

        PanelEstadoProducto.setBackground(new java.awt.Color(255, 255, 255));
        PanelEstadoProducto.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204), 2));

        TextProductoVendido.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        TextProductoVendido.setForeground(new java.awt.Color(51, 106, 180));
        TextProductoVendido.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        TextProductoVendido.setText("Producto");

        EncabezadoProducto.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        EncabezadoProducto.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        EncabezadoProducto.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/ProductoIcon.png"))); // NOI18N
        EncabezadoProducto.setText("Producto Más Vendido Hoy");

        javax.swing.GroupLayout PanelEstadoProductoLayout = new javax.swing.GroupLayout(PanelEstadoProducto);
        PanelEstadoProducto.setLayout(PanelEstadoProductoLayout);
        PanelEstadoProductoLayout.setHorizontalGroup(
            PanelEstadoProductoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(EncabezadoProducto, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 406, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelEstadoProductoLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(TextProductoVendido, javax.swing.GroupLayout.PREFERRED_SIZE, 334, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32))
        );
        PanelEstadoProductoLayout.setVerticalGroup(
            PanelEstadoProductoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelEstadoProductoLayout.createSequentialGroup()
                .addComponent(EncabezadoProducto, javax.swing.GroupLayout.PREFERRED_SIZE, 93, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(TextProductoVendido, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Resumen de Operaciones del Día");

        javax.swing.GroupLayout PanelCardInicioLayout = new javax.swing.GroupLayout(PanelCardInicio);
        PanelCardInicio.setLayout(PanelCardInicioLayout);
        PanelCardInicioLayout.setHorizontalGroup(
            PanelCardInicioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelCardInicioLayout.createSequentialGroup()
                .addGroup(PanelCardInicioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(PanelCardInicioLayout.createSequentialGroup()
                        .addGap(79, 79, 79)
                        .addGroup(PanelCardInicioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(PanelEstadoIngresos, javax.swing.GroupLayout.DEFAULT_SIZE, 374, Short.MAX_VALUE)
                            .addComponent(PanelEstadoComandas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(201, 201, 201)
                        .addGroup(PanelCardInicioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(PanelEstadoProducto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(PanelEstadoMesas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(PanelCardInicioLayout.createSequentialGroup()
                        .addGap(149, 149, 149)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 708, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(10, Short.MAX_VALUE))
        );
        PanelCardInicioLayout.setVerticalGroup(
            PanelCardInicioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelCardInicioLayout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addComponent(jLabel1)
                .addGap(38, 38, 38)
                .addGroup(PanelCardInicioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(PanelEstadoComandas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(PanelEstadoMesas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(82, 82, 82)
                .addGroup(PanelCardInicioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(PanelEstadoIngresos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(PanelEstadoProducto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        PanelVista.add(PanelCardInicio, "card2");
        PanelCardInicio.getAccessibleContext().setAccessibleName("");

        FondoDashboard.add(PanelVista, java.awt.BorderLayout.CENTER);

        getContentPane().add(FondoDashboard, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void UsuarioHeaderMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_UsuarioHeaderMouseClicked
       
    }//GEN-LAST:event_UsuarioHeaderMouseClicked

    private void TextInicioMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_TextInicioMouseEntered
       PanelBtnInicio.setBackground(new Color(126, 137, 191));
    }//GEN-LAST:event_TextInicioMouseEntered

    private void PanelBtnInicioMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_PanelBtnInicioMouseEntered
        PanelBtnInicio.setBackground(new Color(126, 137, 191));
    }//GEN-LAST:event_PanelBtnInicioMouseEntered

    private void PanelBtnInicioMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_PanelBtnInicioMouseExited
        PanelBtnInicio.setBackground(new Color(24, 53, 121));
    }//GEN-LAST:event_PanelBtnInicioMouseExited

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new DashboardFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel BarraModulos;
    private javax.swing.JLabel EncabezadoIngresos;
    private javax.swing.JLabel EncabezadoMesas;
    private javax.swing.JLabel EncabezadoPanel;
    private javax.swing.JLabel EncabezadoProducto;
    private javax.swing.JLabel FechaHeader;
    private javax.swing.JPanel FondoDashboard;
    private javax.swing.JPanel HeaderLogos;
    private javax.swing.JLabel LblCompletadas;
    private javax.swing.JLabel LblEstadistica;
    private javax.swing.JLabel LblPendientes;
    private javax.swing.JLabel LogoHeader;
    private javax.swing.JPanel PanelBarraContenedor;
    private javax.swing.JPanel PanelBarraLibres;
    private javax.swing.JPanel PanelBarraOcupadas;
    private javax.swing.JPanel PanelBtnCerrar;
    private javax.swing.JPanel PanelBtnComandas;
    private javax.swing.JPanel PanelBtnEmpleados;
    private javax.swing.JPanel PanelBtnFacturacion;
    private javax.swing.JPanel PanelBtnInicio;
    private javax.swing.JPanel PanelBtnMenu;
    private javax.swing.JPanel PanelCardInicio;
    private javax.swing.JPanel PanelEstadoComandas;
    private javax.swing.JPanel PanelEstadoIngresos;
    private javax.swing.JPanel PanelEstadoMesas;
    private javax.swing.JPanel PanelEstadoProducto;
    private javax.swing.JPanel PanelVista;
    private javax.swing.JLabel TextCerrarSesion;
    private javax.swing.JLabel TextComandas;
    private javax.swing.JLabel TextCompletas;
    private javax.swing.JLabel TextEmpleados;
    private javax.swing.JLabel TextFacturacion;
    private javax.swing.JLabel TextInicio;
    private javax.swing.JLabel TextPendientes;
    private javax.swing.JLabel TextProductoVendido;
    private javax.swing.JLabel TextTotalComandas;
    private javax.swing.JLabel TextTotalIngresos;
    private javax.swing.JLabel TextTotalProcesado;
    private javax.swing.JLabel Textmenu;
    private javax.swing.JLabel TituloEmpresa;
    private javax.swing.JLabel TotalMesasDisponibles;
    private javax.swing.JLabel TotalMesasOcupadas;
    private javax.swing.JLabel UsuarioHeader;
    private javax.swing.JEditorPane jEditorPane1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
