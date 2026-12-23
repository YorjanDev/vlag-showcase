# Vlag Showcase
> **Nota:** Esta es una copia personal basada en un proyecto académico grupal desarrollado durante mi formación universitaria. Se conserva su alcance original delimitado (gestión de comandas y facturación); las mejoras en esta copia se enfocan en limpieza de configuración, esquema SQL reproducible y pruebas unitarias.

Sistema de comandas de restaurante en **Java Swing** con **MariaDB**, organizado bajo una arquitectura **MVC** (`modelo/`, `dao/`, `servicio/`, `vista/`, `util/`).

## Estructura principal

```text
├── config.properties.example   # Plantilla de conexión a MariaDB
├── restaurantecomandas.sql     # Esquema y datos iniciales de la BD
├── pom.xml                     # Configuración Maven (release 24)
└── src/
    ├── main/java/com/mycompany/vlag/
    │   ├── dao/                # Acceso SQL a MariaDB
    │   ├── modelo/             # POJOs y DTOs de reporte
    │   ├── servicio/           # Reglas de negocio
    │   ├── util/               # DatabaseManager, PasswordUtil, AuditoriaUtil, etc.
    │   └── vista/              # Formularios NetBeans (.java + .form)
    └── test/java/com/mycompany/vlag/servicio/
        └── TasaCambioServiceTest.java
```

## Requisitos en Ubuntu Linux

- JDK 24 o superior (el `pom.xml` usa `maven.compiler.release=24`).
- Maven (`mvn`).
- MariaDB 10.4+ (compatible con MySQL Connector/J 9.2.0).

## 1. Cargar la base de datos

El script SQL del repositorio se encuentra en la raíz como `restaurantecomandas.sql`:

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS restaurantecomandas CHARACTER SET utf8mb4;"
mysql -u root -p restaurantecomandas < restaurantecomandas.sql
```

## 2. Configurar credenciales

Copia la plantilla y edítala con tus datos locales (`config.properties` está ignorado por Git):

```bash
cp config.properties.example config.properties
```

Contenido de `config.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/restaurantecomandas
db.user=root
db.password=tu_contrasena
```

## 3. Compilar, probar y ejecutar

```bash
# Compilar
mvn clean compile

# Ejecutar pruebas unitarias (JUnit 5)
mvn test

# Empaquetar
mvn clean package
```

El `pom.xml` no declara `exec-maven-plugin`, pero `exec.mainClass` apunta a `com.mycompany.vlag.vista.SplashScreenFrame`. Para ejecutarlo desde terminal con Maven:

```bash
mvn org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=com.mycompany.vlag.vista.SplashScreenFrame
```

(También puede ejecutarse `com.mycompany.vlag.vista.LoginFrameVlag` directamente para ir al inicio de sesión.)

## Base de datos (XAMPP / MariaDB)

1. Inicia **Apache** y **MySQL / MariaDB** en tu entorno local (XAMPP o servicio nativo en Linux).
2. Crea una base de datos vacía llamada `restaurantecomandas`.
3. Importa el archivo `database/restaurantecomandas.sql` desde **phpMyAdmin** o por terminal:
   ```bash
   mysql -u root -p restaurantecomandas < database/restaurantecomandas.sql

## Limitaciones conocidas y alcance

    El alcance se delimita exclusivamente a gestión de comandas y facturación; no incluye módulos de inventario, nómina ni contabilidad.

    Pensado para ejecución en entorno local con MariaDB/XAMPP (sin despliegue en la nube ni sincronización multi-sucursal).

Licencia

Distribuido bajo licencia MIT. Consulta el archivo LICENSE para más detalles.
