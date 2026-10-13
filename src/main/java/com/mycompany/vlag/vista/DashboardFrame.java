/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.vlag.vista;
import com.mycompany.vlag.modelo.Usuario;

import java.awt.Color;

/**
 *
 * @author yorkodev
 */


public class DashboardFrame extends javax.swing.JFrame {
    
    private String rolUsuario;
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(DashboardFrame.class.getName());
    private Usuario usuarioActual;
    private GestionEmpleadosPanel panelEmpleados;
    
    public DashboardFrame(Usuario usuario) {
    this.usuarioActual = usuario;
    System.out.println(">>> Entrando al constructor de DashboardFrame con usuario.");
    if (usuario != null) {
        this.rolUsuario = usuario.getRol();
    }
    initComponents(); // Primero se inicializan los componentes de la interfaz
     aplicarPermisosPorRol(); //permisos segun rol del usuario
    configurarFecha(); // Luego se configura la fecha
    actualizarDatosUsuario();//se actualiza datos de usuario + rol
    
    configurarEventoBoton(PanelBtnInicio, TextInicio, () -> {
    java.awt.CardLayout cl = (java.awt.CardLayout) PanelVista.getLayout();
    cl.show(PanelVista, "CARD_INICIO");
    });

    configurarEventoBoton(PanelBtnComandas, TextComandas, () -> {});

    configurarEventoBoton(PanelBtnMenu, Textmenu, () -> {});

    configurarEventoBoton(PanelBtnEmpleados, TextEmpleados, () -> {
    panelEmpleados.recargar();
    java.awt.CardLayout cl = (java.awt.CardLayout) PanelVista.getLayout();
    cl.show(PanelVista, "CARD_EMPLEADOS");
    this.setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
    this.setLocationRelativeTo(null);
    });
    
    configurarEventoBoton(PanelBtnFacturacion, TextFacturacion, () -> {});
   
    configurarEventoBoton(PanelBtnCerrar, jLabel1, () -> {
    confirmarCierreSesion();});
    
    PanelVista.add(PanelCardInicio, "CARD_INICIO");
    panelEmpleados = new GestionEmpleadosPanel(usuarioActual);
    PanelVista.add(panelEmpleados, "CARD_EMPLEADOS");

    // Mostrar la tarjeta de inicio por defecto al abrir el dashboard
    java.awt.CardLayout cl = (java.awt.CardLayout) PanelVista.getLayout();
    cl.show(PanelVista, "CARD_INICIO");
    
    this.setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
    this.setLocationRelativeTo(null);
    
    // Y el resto de tus líneas de posicionamiento...
    java.awt.Dimension pantalla = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
    
    BarraModulos.setBounds(0, HeaderLogos.getHeight(), BarraModulos.getWidth(), pantalla.height - HeaderLogos.getHeight());
    
    int anchoRestante = pantalla.width - BarraModulos.getWidth();
    HeaderLogos.setBounds(BarraModulos.getWidth(), 0, anchoRestante, HeaderLogos.getHeight());
    
    PanelVista.setBounds(
        BarraModulos.getWidth() + 20, 
        HeaderLogos.getHeight() + 20, 
        anchoRestante - 40, 
        pantalla.height - HeaderLogos.getHeight() - 80
    );
    
    this.setTitle("VLAG - Dashboard (" + this.usuarioActual.getNombre() + ")");
}

    /**
     * Creates new form DashboardFrame
     */
    public DashboardFrame() {
        initComponents();
        configurarFecha();
        this.setLocationRelativeTo(null);
        this.setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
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
        } else {
        UsuarioHeader.setText("Invitado ");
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

        // Reasignarles la posición vertical exacta (Y) para que suban y queden ordenados
        PanelBtnComandas.setBounds(0, 50, 200, 70);
        PanelBtnMenu.setBounds(0, 130, 200, 70);
        PanelBtnCerrar.setBounds(0, 210, 200, 70);
        PanelBtnCerrar.setBounds(0, altoBarra - 90, 200, 70);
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
        jLabel1 = new javax.swing.JLabel();
        HeaderLogos = new javax.swing.JPanel();
        LogoHeader = new javax.swing.JLabel();
        TituloEmpresa = new javax.swing.JLabel();
        FechaHeader = new javax.swing.JLabel();
        UsuarioHeader = new javax.swing.JLabel();
        PanelVista = new javax.swing.JPanel();
        PanelCardInicio = new javax.swing.JPanel();
        PanelEstadoComandas = new javax.swing.JPanel();
        CantidadComandas = new javax.swing.JLabel();
        TextEstadoComandas = new javax.swing.JLabel();
        PanelEstadoVentas = new javax.swing.JPanel();
        TextEstadoVentas = new javax.swing.JLabel();
        CantidadVentas = new javax.swing.JLabel();
        BienvenidaUsuario = new javax.swing.JLabel();
        HeaderBienvenida = new javax.swing.JLabel();

        jScrollPane1.setViewportView(jEditorPane1);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        FondoDashboard.setBackground(new java.awt.Color(241, 245, 248));
        FondoDashboard.setToolTipText("");
        FondoDashboard.setPreferredSize(new java.awt.Dimension(1200, 750));
        FondoDashboard.setLayout(new java.awt.BorderLayout());

        BarraModulos.setBackground(new java.awt.Color(24, 53, 121));
        BarraModulos.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        BarraModulos.setPreferredSize(new java.awt.Dimension(200, 0));
        BarraModulos.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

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
        PanelBtnInicio.add(TextInicio, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, 154, -1));

        BarraModulos.add(PanelBtnInicio, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 40, 180, 70));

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
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelBtnComandasLayout.createSequentialGroup()
                .addContainerGap(20, Short.MAX_VALUE)
                .addComponent(TextComandas, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        PanelBtnComandasLayout.setVerticalGroup(
            PanelBtnComandasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelBtnComandasLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(TextComandas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        BarraModulos.add(PanelBtnComandas, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 140, 200, 70));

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
            .addGroup(PanelBtnMenuLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(Textmenu, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        PanelBtnMenuLayout.setVerticalGroup(
            PanelBtnMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelBtnMenuLayout.createSequentialGroup()
                .addComponent(Textmenu, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 14, Short.MAX_VALUE))
        );

        BarraModulos.add(PanelBtnMenu, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 240, 200, 80));
        PanelBtnMenu.getAccessibleContext().setAccessibleName("");

        PanelBtnEmpleados.setBackground(new java.awt.Color(24, 53, 121));

        TextEmpleados.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        TextEmpleados.setForeground(new java.awt.Color(255, 255, 255));
        TextEmpleados.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/Empleado.png"))); // NOI18N
        TextEmpleados.setText("Empleados");

        javax.swing.GroupLayout PanelBtnEmpleadosLayout = new javax.swing.GroupLayout(PanelBtnEmpleados);
        PanelBtnEmpleados.setLayout(PanelBtnEmpleadosLayout);
        PanelBtnEmpleadosLayout.setHorizontalGroup(
            PanelBtnEmpleadosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelBtnEmpleadosLayout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(TextEmpleados, javax.swing.GroupLayout.DEFAULT_SIZE, 175, Short.MAX_VALUE)
                .addContainerGap())
        );
        PanelBtnEmpleadosLayout.setVerticalGroup(
            PanelBtnEmpleadosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelBtnEmpleadosLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(TextEmpleados)
                .addContainerGap(19, Short.MAX_VALUE))
        );

        BarraModulos.add(PanelBtnEmpleados, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 330, 200, 70));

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
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelBtnFacturacionLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(TextFacturacion, javax.swing.GroupLayout.PREFERRED_SIZE, 188, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        PanelBtnFacturacionLayout.setVerticalGroup(
            PanelBtnFacturacionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelBtnFacturacionLayout.createSequentialGroup()
                .addComponent(TextFacturacion)
                .addGap(0, 18, Short.MAX_VALUE))
        );

        BarraModulos.add(PanelBtnFacturacion, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 420, 200, 70));

        PanelBtnCerrar.setBackground(new java.awt.Color(24, 53, 121));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 22)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/CerrarSesion.png"))); // NOI18N
        jLabel1.setText("Cerrar Sesión");

        javax.swing.GroupLayout PanelBtnCerrarLayout = new javax.swing.GroupLayout(PanelBtnCerrar);
        PanelBtnCerrar.setLayout(PanelBtnCerrarLayout);
        PanelBtnCerrarLayout.setHorizontalGroup(
            PanelBtnCerrarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelBtnCerrarLayout.createSequentialGroup()
                .addGap(0, 10, Short.MAX_VALUE)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        PanelBtnCerrarLayout.setVerticalGroup(
            PanelBtnCerrarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelBtnCerrarLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        BarraModulos.add(PanelBtnCerrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 540, 200, 70));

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
                .addComponent(UsuarioHeader, javax.swing.GroupLayout.DEFAULT_SIZE, 850, Short.MAX_VALUE)
                .addContainerGap())
        );
        HeaderLogosLayout.setVerticalGroup(
            HeaderLogosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, HeaderLogosLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(LogoHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(HeaderLogosLayout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(HeaderLogosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(UsuarioHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(FechaHeader)
                    .addGroup(HeaderLogosLayout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addComponent(TituloEmpresa)))
                .addContainerGap())
        );

        FondoDashboard.add(HeaderLogos, java.awt.BorderLayout.NORTH);

        PanelVista.setBackground(new java.awt.Color(255, 255, 255));
        PanelVista.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        PanelVista.setLayout(new java.awt.CardLayout());

        PanelCardInicio.setBackground(new java.awt.Color(255, 255, 255));

        PanelEstadoComandas.setBackground(new java.awt.Color(221, 52, 81));

        CantidadComandas.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        CantidadComandas.setForeground(new java.awt.Color(255, 255, 255));
        CantidadComandas.setText("12 Pendientes");

        TextEstadoComandas.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        TextEstadoComandas.setForeground(new java.awt.Color(255, 255, 255));
        TextEstadoComandas.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        TextEstadoComandas.setText("Comandas Activas:");

        javax.swing.GroupLayout PanelEstadoComandasLayout = new javax.swing.GroupLayout(PanelEstadoComandas);
        PanelEstadoComandas.setLayout(PanelEstadoComandasLayout);
        PanelEstadoComandasLayout.setHorizontalGroup(
            PanelEstadoComandasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelEstadoComandasLayout.createSequentialGroup()
                .addContainerGap(45, Short.MAX_VALUE)
                .addComponent(TextEstadoComandas, javax.swing.GroupLayout.PREFERRED_SIZE, 314, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(43, 43, 43))
            .addGroup(PanelEstadoComandasLayout.createSequentialGroup()
                .addGap(70, 70, 70)
                .addComponent(CantidadComandas, javax.swing.GroupLayout.PREFERRED_SIZE, 247, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        PanelEstadoComandasLayout.setVerticalGroup(
            PanelEstadoComandasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelEstadoComandasLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(TextEstadoComandas, javax.swing.GroupLayout.DEFAULT_SIZE, 61, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(CantidadComandas, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(53, 53, 53))
        );

        PanelEstadoVentas.setBackground(new java.awt.Color(255, 179, 42));
        PanelEstadoVentas.setPreferredSize(new java.awt.Dimension(300, 156));

        TextEstadoVentas.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        TextEstadoVentas.setForeground(new java.awt.Color(255, 255, 255));
        TextEstadoVentas.setText("Ventas Procesadas:");

        CantidadVentas.setBackground(new java.awt.Color(255, 255, 255));
        CantidadVentas.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        CantidadVentas.setForeground(new java.awt.Color(255, 255, 255));
        CantidadVentas.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        CantidadVentas.setText("15 Ventas");

        javax.swing.GroupLayout PanelEstadoVentasLayout = new javax.swing.GroupLayout(PanelEstadoVentas);
        PanelEstadoVentas.setLayout(PanelEstadoVentasLayout);
        PanelEstadoVentasLayout.setHorizontalGroup(
            PanelEstadoVentasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelEstadoVentasLayout.createSequentialGroup()
                .addGap(67, 67, 67)
                .addGroup(PanelEstadoVentasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(CantidadVentas, javax.swing.GroupLayout.PREFERRED_SIZE, 245, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(TextEstadoVentas))
                .addContainerGap(32, Short.MAX_VALUE))
        );
        PanelEstadoVentasLayout.setVerticalGroup(
            PanelEstadoVentasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelEstadoVentasLayout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(TextEstadoVentas)
                .addGap(32, 32, 32)
                .addComponent(CantidadVentas)
                .addContainerGap(72, Short.MAX_VALUE))
        );

        BienvenidaUsuario.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        BienvenidaUsuario.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        BienvenidaUsuario.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/vlag/recursos/SaludoIcon.png"))); // NOI18N
        BienvenidaUsuario.setText("   ¡Bienvenido al Menú de Inicio del Sistema VLAG!");

        HeaderBienvenida.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        HeaderBienvenida.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        HeaderBienvenida.setText("Sistema de Gestión y Comandas - VEGALIA, C.A.");

        javax.swing.GroupLayout PanelCardInicioLayout = new javax.swing.GroupLayout(PanelCardInicio);
        PanelCardInicio.setLayout(PanelCardInicioLayout);
        PanelCardInicioLayout.setHorizontalGroup(
            PanelCardInicioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelCardInicioLayout.createSequentialGroup()
                .addGroup(PanelCardInicioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(PanelCardInicioLayout.createSequentialGroup()
                        .addGap(206, 206, 206)
                        .addComponent(BienvenidaUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 934, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(PanelCardInicioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addGroup(PanelCardInicioLayout.createSequentialGroup()
                            .addContainerGap()
                            .addComponent(PanelEstadoComandas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(136, 136, 136)
                            .addComponent(PanelEstadoVentas, javax.swing.GroupLayout.PREFERRED_SIZE, 400, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, PanelCardInicioLayout.createSequentialGroup()
                            .addGap(316, 316, 316)
                            .addComponent(HeaderBienvenida, javax.swing.GroupLayout.PREFERRED_SIZE, 849, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(362, Short.MAX_VALUE))
        );
        PanelCardInicioLayout.setVerticalGroup(
            PanelCardInicioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelCardInicioLayout.createSequentialGroup()
                .addGap(62, 62, 62)
                .addComponent(BienvenidaUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(HeaderBienvenida, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(155, 155, 155)
                .addGroup(PanelCardInicioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(PanelEstadoVentas, javax.swing.GroupLayout.PREFERRED_SIZE, 223, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(PanelEstadoComandas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(50, Short.MAX_VALUE))
        );

        PanelVista.add(PanelCardInicio, "card2");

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
    private javax.swing.JLabel BienvenidaUsuario;
    private javax.swing.JLabel CantidadComandas;
    private javax.swing.JLabel CantidadVentas;
    private javax.swing.JLabel FechaHeader;
    private javax.swing.JPanel FondoDashboard;
    private javax.swing.JLabel HeaderBienvenida;
    private javax.swing.JPanel HeaderLogos;
    private javax.swing.JLabel LogoHeader;
    private javax.swing.JPanel PanelBtnCerrar;
    private javax.swing.JPanel PanelBtnComandas;
    private javax.swing.JPanel PanelBtnEmpleados;
    private javax.swing.JPanel PanelBtnFacturacion;
    private javax.swing.JPanel PanelBtnInicio;
    private javax.swing.JPanel PanelBtnMenu;
    private javax.swing.JPanel PanelCardInicio;
    private javax.swing.JPanel PanelEstadoComandas;
    private javax.swing.JPanel PanelEstadoVentas;
    private javax.swing.JPanel PanelVista;
    private javax.swing.JLabel TextComandas;
    private javax.swing.JLabel TextEmpleados;
    private javax.swing.JLabel TextEstadoComandas;
    private javax.swing.JLabel TextEstadoVentas;
    private javax.swing.JLabel TextFacturacion;
    private javax.swing.JLabel TextInicio;
    private javax.swing.JLabel Textmenu;
    private javax.swing.JLabel TituloEmpresa;
    private javax.swing.JLabel UsuarioHeader;
    private javax.swing.JEditorPane jEditorPane1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
