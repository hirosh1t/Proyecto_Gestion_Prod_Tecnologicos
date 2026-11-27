BEGIN;

CREATE TABLE IF NOT EXISTS roles (
    id     SERIAL PRIMARY KEY,
    nombre VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS rol_permisos (
    rol_id  INTEGER     NOT NULL REFERENCES roles (id) ON DELETE CASCADE,
    permiso VARCHAR(40) NOT NULL,
    PRIMARY KEY (rol_id, permiso)
);

CREATE TABLE IF NOT EXISTS usuarios (
    id            SERIAL PRIMARY KEY,
    correo        VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(200) NOT NULL,
    rol_id        INTEGER      NOT NULL REFERENCES roles (id),
    creado_en     TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS sesiones (
    id         UUID        PRIMARY KEY,
    usuario_id INTEGER     NOT NULL REFERENCES usuarios (id),
    inicio     TIMESTAMPTZ NOT NULL DEFAULT now(),
    fin        TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS clientes (
    documento      VARCHAR(20)  PRIMARY KEY,
    tipo_documento VARCHAR(10)  CHECK (tipo_documento IN ('DNI', 'RUC', 'CE', 'PASAPORTE')),
    nombre         VARCHAR(100) NOT NULL,
    email          VARCHAR(100) UNIQUE,
    telefono       VARCHAR(20)  NOT NULL,
    direccion      VARCHAR(200),
    usuario_id     INTEGER      UNIQUE REFERENCES usuarios (id),
    registrado_por INTEGER      REFERENCES usuarios (id),
    creado_en      TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS categorias (
    id     SERIAL PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL
);

CREATE UNIQUE INDEX IF NOT EXISTS categorias_nombre_unico ON categorias (lower(nombre));

CREATE TABLE IF NOT EXISTS productos (
    id             SERIAL PRIMARY KEY,
    codigo         VARCHAR(30)    NOT NULL UNIQUE,
    nombre         VARCHAR(120)   NOT NULL,
    especificacion VARCHAR(2000)  NOT NULL,
    precio         NUMERIC(10, 2) NOT NULL CHECK (precio >= 0),
    stock          INTEGER        NOT NULL CHECK (stock >= 0),
    categoria_id   INTEGER        NOT NULL REFERENCES categorias (id),
    activo         BOOLEAN        NOT NULL DEFAULT TRUE,
    imagen         VARCHAR(100),
    creado_en      TIMESTAMPTZ    NOT NULL DEFAULT now(),
    actualizado_en TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS carrito_items (
    sesion_id   UUID        NOT NULL REFERENCES sesiones (id) ON DELETE CASCADE,
    producto_id INTEGER     NOT NULL REFERENCES productos (id),
    cantidad    INTEGER     NOT NULL CHECK (cantidad > 0),
    agregado_en TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (sesion_id, producto_id)
);

CREATE TABLE IF NOT EXISTS ventas (
    id                SERIAL PRIMARY KEY,
    correlativo       INTEGER        NOT NULL UNIQUE CHECK (correlativo > 0),
    numero            VARCHAR(20)    NOT NULL UNIQUE,
    documento         VARCHAR(20)    NOT NULL REFERENCES clientes (documento),
    tipo_documento    VARCHAR(10),
    cliente_nombre    VARCHAR(100)   NOT NULL,
    cliente_email     VARCHAR(100),
    cliente_telefono  VARCHAR(20)    NOT NULL,
    cliente_direccion VARCHAR(200),
    estado            VARCHAR(10)    NOT NULL CHECK (estado IN ('PAGADO')),
    base              NUMERIC(12, 2) NOT NULL CHECK (base >= 0),
    igv               NUMERIC(12, 2) NOT NULL CHECK (igv >= 0),
    total             NUMERIC(12, 2) NOT NULL CHECK (total >= 0),
    fecha             TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS ventas_por_fecha ON ventas (fecha);

CREATE INDEX IF NOT EXISTS ventas_por_cliente ON ventas (documento);

CREATE TABLE IF NOT EXISTS detalle_ventas (
    venta_id        INTEGER        NOT NULL REFERENCES ventas (id) ON DELETE CASCADE,
    producto_id     INTEGER        NOT NULL REFERENCES productos (id),
    codigo          VARCHAR(30)    NOT NULL,
    nombre          VARCHAR(120)   NOT NULL,
    precio_unitario NUMERIC(10, 2) NOT NULL CHECK (precio_unitario >= 0),
    cantidad        INTEGER        NOT NULL CHECK (cantidad > 0),
    subtotal        NUMERIC(12, 2) NOT NULL CHECK (subtotal >= 0),
    PRIMARY KEY (venta_id, producto_id)
);

CREATE TABLE IF NOT EXISTS tokens_recuperacion (
    token_hash CHAR(64)    PRIMARY KEY,
    usuario_id INTEGER     NOT NULL REFERENCES usuarios (id) ON DELETE CASCADE,
    creado_en  TIMESTAMPTZ NOT NULL DEFAULT now(),
    expira_en  TIMESTAMPTZ NOT NULL,
    usado_en   TIMESTAMPTZ
);

CREATE INDEX IF NOT EXISTS tokens_recuperacion_por_usuario ON tokens_recuperacion (usuario_id);

ALTER TABLE rol_permisos DROP CONSTRAINT IF EXISTS rol_permisos_permiso_check;

ALTER TABLE rol_permisos ADD CONSTRAINT rol_permisos_permiso_check CHECK (permiso IN
    ('ADMINISTRAR_ACCESOS', 'REGISTRAR_CLIENTES', 'GESTIONAR_CATALOGO', 'VER_REPORTES'));

INSERT INTO roles (nombre) VALUES ('ADMIN'), ('VENDEDOR'), ('CLIENTE')
ON CONFLICT (nombre) DO NOTHING;

INSERT INTO rol_permisos (rol_id, permiso)
SELECT r.id, p.permiso
FROM roles r
JOIN (VALUES ('ADMIN', 'ADMINISTRAR_ACCESOS'),
             ('ADMIN', 'REGISTRAR_CLIENTES'),
             ('ADMIN', 'GESTIONAR_CATALOGO'),
             ('ADMIN', 'VER_REPORTES'),
             ('VENDEDOR', 'REGISTRAR_CLIENTES')) AS p (rol, permiso) ON p.rol = r.nombre
ON CONFLICT DO NOTHING;

COMMIT;
