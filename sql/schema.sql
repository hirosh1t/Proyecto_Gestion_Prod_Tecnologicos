BEGIN;

CREATE TABLE IF NOT EXISTS roles (
    id     SERIAL PRIMARY KEY,
    nombre VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS rol_permisos (
    rol_id  INTEGER     NOT NULL REFERENCES roles (id) ON DELETE CASCADE,
    permiso VARCHAR(40) NOT NULL CHECK (permiso IN ('ADMINISTRAR_ACCESOS', 'REGISTRAR_CLIENTES', 'GESTIONAR_CATALOGO')),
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

INSERT INTO roles (nombre) VALUES ('ADMIN'), ('VENDEDOR'), ('CLIENTE')
ON CONFLICT (nombre) DO NOTHING;

INSERT INTO rol_permisos (rol_id, permiso)
SELECT r.id, p.permiso
FROM roles r
JOIN (VALUES ('ADMIN', 'ADMINISTRAR_ACCESOS'),
             ('ADMIN', 'REGISTRAR_CLIENTES'),
             ('ADMIN', 'GESTIONAR_CATALOGO'),
             ('VENDEDOR', 'REGISTRAR_CLIENTES')) AS p (rol, permiso) ON p.rol = r.nombre
ON CONFLICT DO NOTHING;

COMMIT;
