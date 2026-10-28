# AGENTS.md

Directrices del proyecto **Vlag** (sistema de comandas de restaurante). Léelas antes de planificar o generar código.

## DIRECTRIZ CRÍTICA: GUI con NetBeans GUI Builder

- **PROHIBIDO** generar código Swing de construcción visual a mano (`new JButton()`, layouts, `panel.add(...)`, configurar `GridBagLayout`, etc.).
- Las vistas son JFrame/JPanel generados por NetBeans y viven en `src/main/java/com/mycompany/vlag/vista/`, cada `.java` con su `.form` hermano (ej. `LoginFrameVlag.java` + `LoginFrameVlag.form`).
- Toda pantalla nueva se diseña en la pestaña **Design** de NetBeans para conservar el `.form`. Si el agente escribe la UI a mano, NetBeans pierde la capacidad de edición visual.
- El agente **solo** genera: listeners/eventos, validación, llamadas a Servicios/DAOs y paso de parámetros. Nunca tocar `initComponents()`, el bloque `//GEN-BEGIN:initComponents...//GEN-END:initComponents` ni `//GEN-BEGIN:variables...//GEN-END:variables`.
- Al pedir una pantalla nueva, el agente **dicta** qué componentes arrastrar y su nombre de variable exacto (ej. "arrastra un `JTextField` y nómbralo `txtCedulaCliente`"), no dibuja la UI en código.
- Editar el `.java` de una vista sin actualizar el `.form` los desincroniza: hacer el cambio desde NetBeans o mantener ambos.
- `pom.xml` incluye `org.netbeans.external:AbsoluteLayout` (el layout que usa el `.form`).

## Build y entorno

- Maven **sin wrapper**. Compilar: `mvn clean compile`. Empaquetar: `mvn clean package`.
- `pom.xml` usa `maven.compiler.release=24`; el IDE local tiene JDK 26. El ERS pide JDK 8+.
- No hay `exec-maven-plugin` declarado: `mvn exec:java` **no** está configurado.
- Entrypoints dispersos: `Vlag.java` es un `main` de prueba que lista clientes; el login real está en `LoginFrameVlag.main()`. `exec.mainClass` apunta a `com.mycompany.vlag.Vlag`. Confirmar cuál usar antes de "arrancar la app".
- `.gitignore` excluye `target/`, `.idea/`, `*.class`.

## Arquitectura (MVC estricto) — paquete raíz `com.mycompany.vlag`

- `modelo/` → POJO (sin SQL). `dao/` → único lugar con sentencias SQL y acceso a MariaDB. `servicio/` → reglas de negocio. `vista/` → JFrame/JPanel NetBeans. `util/` → infraestructura (`DatabaseManager`, `PasswordUtil`).
- Solo los DAO contienen SQL y hablan con la BD. Las vistas no consultan la BD directamente; pasan por un servicio.
- Despliegue objetivo Windows: usar `File.separator` en rutas; empaquetado final `.exe` (ej. Launch4j) a partir del `.jar`.

## Base de datos

- MariaDB 10.4 con motor **InnoDB**. Esquema fuente de verdad: `restaurantecomandas.sql` (tablas en español: `empleado`, `pedido`, `detalle_pedido`, `producto`, `categoria`, `mesa`, `factura`, `tasa_cambio`, `gestion_cliente`).
- Catálogo de productos (módulo Menú): `categoria` se siembra con IDs fijos 1=Platillos Principales, 2=Entradas, 3=Bebidas, 4=Postres; `producto.estado` usa `'Activo'`/`'Inactivo'` (default `'Activo'`). `producto.id_categoria` es FK `RESTRICT` a `categoria`.
- Conexión centralizada en `util/DatabaseManager.java`: JDBC puro `jdbc:mysql://localhost:3306/restaurantecomandas`, usuario `root` sin contraseña. Ajustar host/credenciales para LAN; no duplicar conexiones.
- Driver actual: MySQL Connector/J 9.2.0 (compatible con MariaDB). `lib/` conserva jars legacy (mysql-connector-j-26.7.0, jbcrypt) además de las dependencias Maven.
- Hashing de contraseñas con **BCrypt** (`util/PasswordUtil`, strength 12). Nunca guardar contraseñas en texto plano.

## Reglas de negocio inmutables

- **Dinero**: conversión USD→VES e IVA **siempre** con `BigDecimal`. Nunca `double`/`float`.
- **Borrado**: prohibido `DELETE` en BD para productos facturados y comandas (se actualiza el campo `estado` a inactivo). Los **empleados se eliminan físicamente** (`DELETE`) según el ERS.
- **Máquina de estados de comanda**: un platillo cuyo estado pasó a "En Preparación" no puede ser eliminado ni modificado por un mesero; se requiere una ventana modal con PIN/contraseña de Administrador.
- **Concurrencia de mesas**: bloquear a nivel transaccional o de aplicación para evitar que dos terminales modifiquen la comanda de la misma mesa a la vez.
- **Stock**: regla pausada; modelos de producto genéricos según el ERS inicial.
- **Productos (Menú)**: el botón Eliminar borra físicamente el producto del catálogo. Si el producto ya fue vendido (existe en `detalle_pedido`; FK `RESTRICT`), el servicio aplica baja lógica `estado='Inactivo'` en lugar del `DELETE` para no romper la integridad.
- **RBAC** dinámico en el DashboardFrame, ocultando/deshabilitando componentes según rol: Administrador (todo), Mesero (mapa de mesas/pedidos), Cocina (monitor de producción FIFO con alerta de color a los >15 min), Cajero (cobros, facturación, cierre de caja, tasa BCV).

## Auditoría y trazabilidad

- Log **local en archivo de texto** (`auditoria.log`/`.txt` en raíz o directorio predefinido), **NO** en la BD.
- Formato exacto: `[Timestamp Exacto] | [ID_Empleado] | [Nivel: INFO/WARNING] | [Acción Realizada]`.
- Registrar acciones críticas: anulaciones, cambio de tasa, eliminación de personal (nivel WARNING), intentos de acceso fallidos.

## Gotchas verificados (revisar antes de codificar)

- **Mayúsculas de `estado`** (resuelto): la BD y `UsuarioDAO` usan `'Activo'`/`'Inactivo'` de forma consistente.
- `UsuarioDAO.eliminarUsuario()` ejecuta borrado físico: es el comportamiento **correcto y esperado** para empleados según el ERS.
- `pom.xml` aún **no** incluye ZXing (códigos QR) ni Apache PDFBox (facturas/reportes) exigidos por el ERS.
- Variables privadas con nombres de negocio en PascalCase (`txtUser`, `FondoLogin`); mantener la convención de nombres en español (clases, métodos, variables, labels y tablas).
- `GestionMenuPanel.ListProductos` está declarado como `JList<String>` (generado por NetBeans): para usar `DefaultListModel<Producto>` y `RendererProductos` hay que hacer casteos raw (`(javax.swing.ListModel)`, `(javax.swing.ListCellRenderer)`) y leer el producto seleccionado desde el `DefaultListModel` por índice, no desde `ListProductos.getSelectedValue()`.

## Flujo de trabajo

- El usuario revisa el proyecto y decide **qué archivo editar y cuándo**. No adelantar refactors ni modificar archivos no indicados.
- Los cambios se desarrollan por partes, un fichero a la vez.
