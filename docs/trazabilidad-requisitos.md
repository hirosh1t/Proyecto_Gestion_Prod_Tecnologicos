# Trazabilidad de RF, HU y criterios de aceptación

El documento original plantea varias historias para una tienda web. En este proyecto se implementan como flujos de escritorio Swing, con catálogo de solo lectura disponible antes de iniciar sesión y compra para cuentas con rol `CLIENTE`.

| RF / HU | Función y resultado implementado | Estado |
|---|---|---|
| RF-01 / HU-01 | Registro de cliente con tipo y número de documento, nombre, correo, teléfono y contraseña; crea usuario y cliente en una transacción. Envía confirmación cuando SMTP está configurado. | Implementado |
| RF-02 / HU-02 | Inicio de sesión con correo para clientes o nombre de usuario para personal; contraseñas PBKDF2 y rechazo de credenciales incorrectas. | Implementado |
| RF-03 / HU-03 | Roles Administrador, Vendedor y Cliente con permisos separados. La interfaz Swing oculta las secciones administrativas a los demás roles. | Adaptado a escritorio |
| RF-04 / HU-04 | Cierre de sesión que cierra la ventana actual y vuelve al acceso. | Implementado |
| RF-05 / HU-05 | Código aleatorio de recuperación con expiración de 30 minutos, guardado como hash y enviado por SMTP; uso único al cambiar contraseña. | Implementado con SMTP |
| RF-06 / HU-06 | Perfil del cliente para actualizar nombre, tipo de documento, teléfono y dirección. | Implementado |
| RF-07 / HU-07 | Claves únicas para documento y correo (sin distinguir mayúsculas); la aplicación muestra el error si se repiten. | Implementado |
| RF-08 / HU-08 | Alta de producto con código, nombre, categoría, especificación, precio, stock y mínimo. | Implementado |
| RF-09 / HU-09 | Edición de los datos del producto existente. | Implementado |
| RF-10 / HU-10 | Baja lógica: el producto inactivo no aparece en el catálogo y conserva sus referencias históricas. | Implementado |
| RF-11 / HU-11 | Creación y asignación de categorías desde la gestión de productos. | Implementado |
| RF-12 / HU-12 | Ajuste directo de existencias desde la ficha del producto. | Implementado |
| RF-13 / HU-13 | Validación de precios no positivos, stock y mínimos negativos, y cantidades de compra inválidas. | Implementado |
| RF-14 / HU-14 | Alertas visibles para productos agotados o en/bajo el stock mínimo. | Implementado |
| RF-15 / HU-15 | Código SKU como clave primaria; PostgreSQL impide duplicados. | Implementado |
| RF-16 / HU-16 | Carga de JPG/PNG, validación de contenido y tamaño, almacenamiento binario y visualización en ficha técnica. | Implementado |
| RF-17 / HU-17 | Catálogo de solo lectura disponible desde la pantalla de acceso, sin iniciar sesión. | Implementado |
| RF-18 / HU-18 | Búsqueda por nombre, SKU o especificación mientras se escribe. | Implementado |
| RF-19 / HU-19 | Filtro por categoría. | Implementado |
| RF-20 / HU-20 | Ficha con especificación, categoría, precio, existencia e imagen del producto. | Implementado |
| RF-21 / HU-21 | Orden por nombre, precio ascendente/descendente y existencia. | Implementado |
| RF-22 / HU-22 | Paginación de 12 productos por página, consultada en PostgreSQL. | Implementado |
| RF-23 / HU-23 | Estado agotado y botón para agregar deshabilitado cuando stock = 0. | Implementado |
| RF-24 / HU-24 | Agregar producto y cantidad al carrito. | Implementado |
| RF-25 / HU-25 | Comprobación de stock al agregar y de nuevo al confirmar la compra. | Implementado |
| RF-26 / HU-26 | Cambiar cantidad o quitar una línea recalcula el carrito. | Implementado |
| RF-27 / HU-27 | Subtotales y total con `BigDecimal`. | Implementado |
| RF-28 / HU-28 | Carrito persistido por cuenta en PostgreSQL; permanece al cambiar de pestaña o reiniciar sesión. | Implementado |
| RF-29 / HU-29 | Vaciar carrito y eliminar sus líneas persistidas. | Implementado |
| RF-30 / HU-30 | Detalle de venta conserva nombre y precio unitario al momento de comprar. | Implementado |
| RF-31 / HU-31 | Dirección de entrega y tarifa de envío sumada al total y almacenada con la venta. | Implementado con tarifa plana |
| RF-32 / HU-32 | Orden `V-0001`, `V-0002`, etc. generada con secuencia de PostgreSQL. | Implementado |
| RF-33 / HU-33 | Descuento de stock en la misma transacción de la venta. | Implementado |
| RF-34 / HU-34 | `COMMIT` o `ROLLBACK` para encabezado, detalles y existencias. | Implementado |
| RF-35 / HU-35 | Comprobante mostrado en pantalla tras la compra. | Implementado |
| RF-36 / HU-36 | Cliente ve su propio historial de pedidos y totales. | Implementado |
| RF-37 / HU-37 | Reporte de ventas entre fechas, con total consolidado. | Implementado |
| RF-38 / HU-38 | Ranking de artículos vendidos por unidades e importe. | Implementado |
| RF-39 / HU-39 | Listado de clientes y resumen de compras/consumo acumulado. | Implementado |
| RF-40 / HU-40 | Exportación CSV de ventas, inventario, productos vendidos y resumen de clientes. | Implementado |

## Condiciones externas y diferencias de alcance

- PostgreSQL debe estar creado y accesible; al iniciar, `db/schema.sql` crea o actualiza las tablas.
- El correo de alta y recuperación requiere un servidor SMTP con SSL (puerto 465 por defecto) configurado mediante `SMTP_HOST`, `SMTP_PORT`, `SMTP_USER`, `SMTP_PASSWORD` y, opcionalmente, `SMTP_FROM`. Sin este servicio no se puede entregar correo; la creación local de cuentas sigue disponible.
- El costo de envío es una tarifa plana configurable con `SHIPPING_COST`; no hay tabla de zonas ni cálculo geográfico porque el informe no define tarifas o distancias.
- La interfaz conserva la intención de los flujos web en JFrame. No hay rutas HTTP ni acceso a una tienda web.
- RF-40 permite CSV, una de las dos salidas admitidas por el criterio; no implementa PDF.
