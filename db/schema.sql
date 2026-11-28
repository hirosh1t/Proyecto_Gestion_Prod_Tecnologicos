CREATE TABLE IF NOT EXISTS categorias (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS clientes (
    documento VARCHAR(30) PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    telefono VARCHAR(30) NOT NULL,
    tipo_documento VARCHAR(20) NOT NULL DEFAULT 'DNI',
    correo VARCHAR(160) UNIQUE,
    direccion TEXT NOT NULL DEFAULT '',
    usuario_id BIGINT UNIQUE
);

CREATE TABLE IF NOT EXISTS productos (
    codigo VARCHAR(40) PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    especificacion TEXT NOT NULL,
    categoria_id BIGINT NOT NULL REFERENCES categorias(id),
    precio NUMERIC(12, 2) NOT NULL CHECK (precio > 0),
    stock INTEGER NOT NULL CHECK (stock >= 0),
    stock_minimo INTEGER NOT NULL DEFAULT 5 CHECK (stock_minimo >= 0),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    imagen BYTEA,
    imagen_tipo VARCHAR(30)
);

CREATE TABLE IF NOT EXISTS usuarios (
    id BIGSERIAL PRIMARY KEY,
    nombre_usuario VARCHAR(160) NOT NULL UNIQUE,
    nombre_completo VARCHAR(120) NOT NULL,
    password_hash VARCHAR(180) NOT NULL,
    rol VARCHAR(20) NOT NULL CHECK (rol IN ('ADMINISTRADOR', 'VENDEDOR', 'CLIENTE')),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    correo VARCHAR(160)
);

ALTER TABLE clientes ADD COLUMN IF NOT EXISTS tipo_documento VARCHAR(20) NOT NULL DEFAULT 'DNI';
ALTER TABLE clientes ADD COLUMN IF NOT EXISTS correo VARCHAR(160);
ALTER TABLE clientes ADD COLUMN IF NOT EXISTS direccion TEXT NOT NULL DEFAULT '';
ALTER TABLE clientes ADD COLUMN IF NOT EXISTS usuario_id BIGINT UNIQUE;
ALTER TABLE clientes DROP CONSTRAINT IF EXISTS clientes_usuario_id_fkey;
ALTER TABLE clientes ADD CONSTRAINT clientes_usuario_id_fkey
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id);
CREATE UNIQUE INDEX IF NOT EXISTS idx_clientes_correo
    ON clientes(LOWER(correo)) WHERE correo IS NOT NULL;
ALTER TABLE productos ADD COLUMN IF NOT EXISTS imagen BYTEA;
ALTER TABLE productos ADD COLUMN IF NOT EXISTS imagen_tipo VARCHAR(30);
ALTER TABLE usuarios ADD COLUMN IF NOT EXISTS activo BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE usuarios ADD COLUMN IF NOT EXISTS correo VARCHAR(160);
ALTER TABLE usuarios ALTER COLUMN nombre_usuario TYPE VARCHAR(160);
ALTER TABLE usuarios DROP CONSTRAINT IF EXISTS usuarios_rol_check;
ALTER TABLE usuarios ADD CONSTRAINT usuarios_rol_check
    CHECK (rol IN ('ADMINISTRADOR', 'VENDEDOR', 'CLIENTE'));
CREATE UNIQUE INDEX IF NOT EXISTS idx_usuarios_nombre_lower
    ON usuarios(LOWER(nombre_usuario));
CREATE UNIQUE INDEX IF NOT EXISTS idx_usuarios_correo_lower
    ON usuarios(LOWER(correo)) WHERE correo IS NOT NULL;

CREATE TABLE IF NOT EXISTS ventas (
    id BIGSERIAL PRIMARY KEY,
    numero_venta VARCHAR(40) NOT NULL UNIQUE,
    cliente_documento VARCHAR(30) NOT NULL REFERENCES clientes(documento),
    fecha TIMESTAMP NOT NULL,
    total NUMERIC(14, 2) NOT NULL CHECK (total >= 0),
    direccion_envio TEXT NOT NULL DEFAULT '',
    costo_envio NUMERIC(12, 2) NOT NULL DEFAULT 0 CHECK (costo_envio >= 0)
);

ALTER TABLE ventas ADD COLUMN IF NOT EXISTS direccion_envio TEXT NOT NULL DEFAULT '';
ALTER TABLE ventas ADD COLUMN IF NOT EXISTS costo_envio NUMERIC(12, 2) NOT NULL DEFAULT 0;

CREATE TABLE IF NOT EXISTS detalle_venta (
    id BIGSERIAL PRIMARY KEY,
    venta_id BIGINT NOT NULL REFERENCES ventas(id) ON DELETE CASCADE,
    producto_codigo VARCHAR(40) NOT NULL REFERENCES productos(codigo),
    nombre_producto VARCHAR(120) NOT NULL,
    cantidad INTEGER NOT NULL CHECK (cantidad > 0),
    precio_unitario NUMERIC(12, 2) NOT NULL CHECK (precio_unitario > 0),
    subtotal NUMERIC(14, 2) NOT NULL CHECK (subtotal >= 0),
    UNIQUE (venta_id, producto_codigo)
);

CREATE INDEX IF NOT EXISTS idx_productos_nombre ON productos(nombre);
CREATE INDEX IF NOT EXISTS idx_ventas_fecha ON ventas(fecha);
CREATE INDEX IF NOT EXISTS idx_detalle_producto ON detalle_venta(producto_codigo);

CREATE SEQUENCE IF NOT EXISTS venta_numero_seq START WITH 1;

CREATE TABLE IF NOT EXISTS carrito_items (
    usuario_id BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    producto_codigo VARCHAR(40) NOT NULL REFERENCES productos(codigo) ON DELETE CASCADE,
    cantidad INTEGER NOT NULL CHECK (cantidad > 0),
    PRIMARY KEY (usuario_id, producto_codigo)
);

CREATE TABLE IF NOT EXISTS tokens_recuperacion (
    usuario_id BIGINT PRIMARY KEY REFERENCES usuarios(id) ON DELETE CASCADE,
    token_hash CHAR(64) NOT NULL,
    vence_en TIMESTAMP NOT NULL
);
