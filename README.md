# Gestión y venta de productos técnicos

Aplicación de escritorio en Java 21 (Swing/JFrame) con persistencia en PostgreSQL. Permite iniciar sesión por roles, administrar productos y clientes, registrar ventas con control transaccional de stock y consultar/exportar reportes de ventas.

## Requisitos

- JDK 21 o superior.
- PostgreSQL.
- Estas librerías en la carpeta `lib/` (Git no incluye los archivos `.jar`):
  - `postgresql-42.7.15.jar` (driver JDBC).
  - `flatlaf-3.8.jar` y `flatlaf-extras-3.8.jar` (apariencia de la interfaz).
  - `jsvg-2.2.0.jar` (iconos).

## Preparación de PostgreSQL

1. Crea una base de datos llamada `gestion_productos` (o configura otra en `DB_URL`).
2. Copia `config.properties.example` con el nombre `config.properties` en la carpeta raíz del proyecto y completa `db.user` y `db.password`. Este archivo está excluido de Git, por lo que las credenciales locales no se publican.

   Como alternativa, se pueden definir las variables de entorno en PowerShell:

   ```powershell
   $env:DB_URL = "jdbc:postgresql://localhost:5432/gestion_productos"
   $env:DB_USER = "postgres"
   $env:DB_PASSWORD = "tu-clave-local"
   ```

3. Inicia la aplicación desde la carpeta raíz del proyecto. Al primer inicio crea las tablas y solicita registrar la cuenta de administrador inicial y su correo de recuperación. El administrador puede crear cuentas de vendedor desde la sección **Usuarios**; los clientes pueden registrarse desde la pantalla de acceso.

### Datos de demostración (solo desarrollo)

Después de crear la base y antes de abrir la aplicación, ejecuta `db/seed-demo.sql` desde pgAdmin o `psql`:

```powershell
psql -h localhost -U postgres -d gestion_productos -f db/seed-demo.sql
```

El script se puede ejecutar más de una vez: no repite categorías, productos, cuentas ni ventas, y solo descuenta existencias cuando registra una venta de demostración nueva.

| Rol | Usuario | Contraseña |
|---|---|---|
| Administrador | `demo.admin` | `DemoAdmin123!` |
| Vendedor | `demo.vendedor` | `DemoVendedor123!` |
| Cliente | `demo.cliente` (o `demo.cliente@local.test`) | `DemoCliente123!` |

Las cuentas y contraseñas son públicas para pruebas locales. **No ejecutes este script en producción ni uses esas claves en otros sistemas.** El script incluye ventas de demostración y una cuenta de cliente vinculada al perfil `DEMO-CLI-001`.

## Ejecutar desde Eclipse

1. En el explorador de archivos, copia `config.properties.example` y nombra la copia `config.properties`.
2. Abre `config.properties` en la raíz del proyecto y cambia `db.user` y `db.password` por las credenciales locales de PostgreSQL. Guarda el archivo.
3. En Eclipse, expande `src` → `app`, haz clic derecho en `Main.java` y elige **Run As → Java Application**. No escribas el nombre del módulo en el campo **Project** de la configuración de ejecución; Eclipse lo toma de `module-info.java`.
4. Si ya tenías una configuración de ejecución, abre **Run → Run Configurations…**, selecciona **Java Application → Main**, confirma que **Project** sea `Proyecto_Gestion_Prod_Tecnologicos` y que **Main class** sea `app.Main`, pulsa **Apply** y **Run**.

La aplicación encuentra `config.properties` y `db/schema.sql` buscando desde la carpeta de ejecución hacia las carpetas superiores del proyecto. Las variables de entorno, si están definidas, tienen prioridad sobre `config.properties`.

## Compilar e iniciar en PowerShell

```powershell
$sources = Get-ChildItem src -Recurse -Filter '*.java' | ForEach-Object { $_.FullName }
javac --release 21 -encoding UTF-8 --module-path lib -d bin $sources
java --module-path "bin;lib" --module proyecto_gestion_productos/app.Main
```

La aplicación busca `db/schema.sql` relativo a la carpeta desde donde se inicia.

## Diseño POO

- **Abstracción y herencia:** `Usuario` es abstracta; `Administrador`, `Vendedor` y `ClienteUsuario` heredan sus datos y reglas.
- **Polimorfismo e interfaz:** los tres roles implementan `Autorizable` y resuelven `tienePermiso` según su rol.
- **Interfaces de persistencia:** `CrudRepository` define operaciones comunes implementadas por los repositorios JDBC.
- **Interfaz de reportes:** `ExportadorReporte` permite exportar usando `ExportadorCsv`.
- **Relaciones:** una `Venta` pertenece a un `Cliente` y compone varios `DetalleVenta`; cada detalle referencia un `Producto`. PostgreSQL refuerza estas relaciones con claves foráneas.
- **Integridad:** el registro de una venta, sus detalles y el descuento de stock se ejecutan en una única transacción con `COMMIT` o `ROLLBACK`.

La matriz de los 40 requisitos, historias de usuario y criterios de aceptación está en [docs/trazabilidad-requisitos.md](./docs/trazabilidad-requisitos.md). La aplicación cubre esos flujos en escritorio. El envío se calcula con tarifa plana configurable y los reportes se exportan como CSV; no incluye pasarela de pago ni facturación electrónica.

Para habilitar correos de confirmación y recuperación de contraseña, completa opcionalmente las propiedades `smtp.host`, `smtp.port`, `smtp.user`, `smtp.password` y `smtp.from` en `config.properties`. SMTP utiliza SSL en el puerto 465 por defecto.
