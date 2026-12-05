-- SOLO PARA DESARROLLO/PRUEBAS. No ejecutar en una base de datos de producción.
-- Requiere que db/schema.sql ya haya sido aplicado.
-- Las contraseñas de demostración son públicas y no deben reutilizarse.
BEGIN;

INSERT INTO categorias (nombre) VALUES
    ('Computadoras'),
    ('Periféricos'),
    ('Redes')
ON CONFLICT (nombre) DO NOTHING;

-- Hashes PBKDF2-HMAC-SHA256 (210000 iteraciones), compatibles con PasswordHasher.
INSERT INTO usuarios (nombre_usuario, nombre_completo, password_hash, rol, activo, correo) VALUES
    ('demo.admin', 'Administrador de prueba',
     '210000$AAECAwQFBgcICQoLDA0ODw==$eSaJVjtrbDjnK9EOrmxvgNnoxUpaeek+aGAJ4eLsn7A=',
     'ADMINISTRADOR', TRUE, 'demo.admin@local.test'),
    ('demo.vendedor', 'Vendedor de prueba',
     '210000$AAECAwQFBgcICQoLDA0ODw==$GLEWn1lKHicfs07Nrhwo0DdShIdsATHjvigmJAhp1GM=',
     'VENDEDOR', TRUE, 'demo.vendedor@local.test'),
    ('demo.cliente', 'Cliente de prueba',
     '210000$AAECAwQFBgcICQoLDA0ODw==$DPzooNeg/Q13XWKe4Nf4j1opYXLgucYq1TDyntqfkoE=',
     'CLIENTE', TRUE, 'demo.cliente@local.test')
ON CONFLICT DO NOTHING;

INSERT INTO clientes (documento, tipo_documento, nombre, telefono, correo, direccion, usuario_id)
SELECT 'DEMO-CLI-001', 'DNI', 'Cliente de prueba', '900111222',
       'demo.cliente@local.test', 'Av. Los Ensayos 123', u.id
FROM usuarios u
WHERE u.nombre_usuario = 'demo.cliente' AND u.rol = 'CLIENTE'
ON CONFLICT (documento) DO NOTHING;

INSERT INTO clientes (documento, tipo_documento, nombre, telefono, correo, direccion)
VALUES ('DEMO-CLI-002', 'DNI', 'María Ejemplo', '900333444',
        'maria.ejemplo@local.test', 'Jr. Muestras 456')
ON CONFLICT (documento) DO NOTHING;

INSERT INTO productos
    (codigo, nombre, especificacion, categoria_id, precio, stock, stock_minimo, activo)
SELECT datos.codigo, datos.nombre, datos.especificacion, c.id,
       datos.precio, datos.stock, datos.stock_minimo, TRUE
FROM (VALUES
    ('DEMO-LAP-001', 'Laptop de prueba', 'Laptop 15 pulgadas, 16 GB RAM, SSD 512 GB',
     'Computadoras', 2499.90::NUMERIC, 8, 2),
    ('DEMO-MOU-001', 'Mouse inalámbrico', 'Mouse óptico USB, conexión inalámbrica',
     'Periféricos', 39.90::NUMERIC, 25, 5),
    ('DEMO-KEY-001', 'Teclado mecánico', 'Teclado USB, distribución español',
     'Periféricos', 89.90::NUMERIC, 0, 5),
    ('DEMO-ROU-001', 'Router de prueba', 'Router Wi-Fi de doble banda',
     'Redes', 189.50::NUMERIC, 12, 3),
    ('DEMO-CAB-001', 'Cable de red', 'Cable Ethernet Cat 6, 2 metros',
     'Redes', 12.90::NUMERIC, 50, 10)
) AS datos(codigo, nombre, especificacion, categoria, precio, stock, stock_minimo)
JOIN categorias c ON c.nombre = datos.categoria
ON CONFLICT (codigo) DO NOTHING;

DO $seed$
DECLARE
    venta_id BIGINT;
BEGIN
    INSERT INTO ventas
        (numero_venta, cliente_documento, fecha, total, direccion_envio, costo_envio)
    VALUES
        ('V-DEMO-0001', 'DEMO-CLI-001', CURRENT_TIMESTAMP - INTERVAL '1 day',
         2594.70, 'Av. Los Ensayos 123', 15.00)
    ON CONFLICT (numero_venta) DO NOTHING
    RETURNING id INTO venta_id;

    IF venta_id IS NOT NULL THEN
        UPDATE productos SET stock = stock - 1
        WHERE codigo = 'DEMO-LAP-001' AND activo AND stock >= 1;
        IF NOT FOUND THEN
            RAISE EXCEPTION 'No hay stock suficiente para sembrar DEMO-LAP-001';
        END IF;

        UPDATE productos SET stock = stock - 2
        WHERE codigo = 'DEMO-MOU-001' AND activo AND stock >= 2;
        IF NOT FOUND THEN
            RAISE EXCEPTION 'No hay stock suficiente para sembrar DEMO-MOU-001';
        END IF;

        INSERT INTO detalle_venta
            (venta_id, producto_codigo, nombre_producto, cantidad, precio_unitario, subtotal)
        VALUES
            (venta_id, 'DEMO-LAP-001', 'Laptop de prueba', 1, 2499.90, 2499.90),
            (venta_id, 'DEMO-MOU-001', 'Mouse inalámbrico', 2, 39.90, 79.80);
    END IF;
END;
$seed$;

DO $seed$
DECLARE
    venta_id BIGINT;
BEGIN
    INSERT INTO ventas
        (numero_venta, cliente_documento, fecha, total, direccion_envio, costo_envio)
    VALUES
        ('V-DEMO-0002', 'DEMO-CLI-002', CURRENT_TIMESTAMP,
         228.20, 'Jr. Muestras 456', 0.00)
    ON CONFLICT (numero_venta) DO NOTHING
    RETURNING id INTO venta_id;

    IF venta_id IS NOT NULL THEN
        UPDATE productos SET stock = stock - 1
        WHERE codigo = 'DEMO-ROU-001' AND activo AND stock >= 1;
        IF NOT FOUND THEN
            RAISE EXCEPTION 'No hay stock suficiente para sembrar DEMO-ROU-001';
        END IF;

        UPDATE productos SET stock = stock - 3
        WHERE codigo = 'DEMO-CAB-001' AND activo AND stock >= 3;
        IF NOT FOUND THEN
            RAISE EXCEPTION 'No hay stock suficiente para sembrar DEMO-CAB-001';
        END IF;

        INSERT INTO detalle_venta
            (venta_id, producto_codigo, nombre_producto, cantidad, precio_unitario, subtotal)
        VALUES
            (venta_id, 'DEMO-ROU-001', 'Router de prueba', 1, 189.50, 189.50),
            (venta_id, 'DEMO-CAB-001', 'Cable de red', 3, 12.90, 38.70);
    END IF;
END;
$seed$;

COMMIT;
