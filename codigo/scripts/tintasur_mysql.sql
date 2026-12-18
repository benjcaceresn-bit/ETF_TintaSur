SET NAMES utf8mb4;

DROP DATABASE IF EXISTS tintasur;
CREATE DATABASE tintasur CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE tintasur;

CREATE TABLE tipo_orden (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_tipo_orden PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_orden_descripcion UNIQUE (descripcion)
);

CREATE TABLE estado_orden (
    id_estado    INT          NOT NULL,
    descripcion  VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_estado_orden PRIMARY KEY (id_estado),
    CONSTRAINT uq_estado_orden_descripcion UNIQUE (descripcion)
);

CREATE TABLE cliente (
    rut       VARCHAR(10)   NOT NULL,
    nombre    VARCHAR(100)  NOT NULL,
    telefono  CHAR(9)       NOT NULL,
    correo    VARCHAR(100)  NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut),
    CONSTRAINT ck_cliente_rut CHECK (rut REGEXP '^[0-9]{7,8}-[0-9kK]$'),
    CONSTRAINT ck_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
);

CREATE TABLE orden (
    codigo         CHAR(7)       NOT NULL,
    id_tipo        INT           NOT NULL,
    id_estado      INT           NOT NULL,
    rut_cliente    VARCHAR(10)   NOT NULL,
    fecha_ingreso  DATE          NOT NULL,
    descripcion    VARCHAR(200)  NOT NULL,
    cantidad       INT           NOT NULL,
    CONSTRAINT pk_orden PRIMARY KEY (codigo),
    CONSTRAINT fk_orden_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_orden (id_tipo),
    CONSTRAINT fk_orden_estado FOREIGN KEY (id_estado) REFERENCES estado_orden (id_estado),
    CONSTRAINT fk_orden_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT ck_orden_codigo CHECK (codigo REGEXP '^[A-Z]{2}-[0-9]{4}$'),
    CONSTRAINT ck_orden_cantidad CHECK (cantidad BETWEEN 1 AND 1000)
);

CREATE TABLE orden_gran_formato (
    orden_codigo  CHAR(7)       NOT NULL,
    ancho_cm      DECIMAL(6,2)  NOT NULL,
    alto_cm       DECIMAL(6,2)  NOT NULL,
    material      VARCHAR(20)   NOT NULL,
    CONSTRAINT pk_orden_gran_formato PRIMARY KEY (orden_codigo),
    CONSTRAINT fk_gran_formato_orden FOREIGN KEY (orden_codigo)
        REFERENCES orden (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_gran_formato_ancho CHECK (ancho_cm BETWEEN 50 AND 500),
    CONSTRAINT ck_gran_formato_alto CHECK (alto_cm BETWEEN 50 AND 300),
    CONSTRAINT ck_gran_formato_material CHECK (material IN ('Lona', 'Vinilo', 'Tela banner'))
);

CREATE TABLE orden_papeleria (
    orden_codigo  CHAR(7)      NOT NULL,
    formato       VARCHAR(2)   NOT NULL,
    papel         VARCHAR(10)  NOT NULL,
    doble_cara    BOOLEAN      NOT NULL,
    CONSTRAINT pk_orden_papeleria PRIMARY KEY (orden_codigo),
    CONSTRAINT fk_papeleria_orden FOREIGN KEY (orden_codigo)
        REFERENCES orden (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_papeleria_formato CHECK (formato IN ('A5', 'A4', 'A3')),
    CONSTRAINT ck_papeleria_papel CHECK (papel IN ('Bond', 'Couché', 'Kraft'))
);

CREATE TABLE orden_textil (
    orden_codigo  CHAR(7)      NOT NULL,
    prenda        VARCHAR(10)  NOT NULL,
    colores       INT          NOT NULL,
    CONSTRAINT pk_orden_textil PRIMARY KEY (orden_codigo),
    CONSTRAINT fk_textil_orden FOREIGN KEY (orden_codigo)
        REFERENCES orden (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_textil_prenda CHECK (prenda IN ('Polera', 'Polerón', 'Gorro')),
    CONSTRAINT ck_textil_colores CHECK (colores BETWEEN 1 AND 6)
);

INSERT INTO tipo_orden (id_tipo, descripcion) VALUES (1, 'Gran formato');
INSERT INTO tipo_orden (id_tipo, descripcion) VALUES (2, 'Papelería');
INSERT INTO tipo_orden (id_tipo, descripcion) VALUES (3, 'Textil');

INSERT INTO estado_orden (id_estado, descripcion) VALUES (1, 'Cotizada');
INSERT INTO estado_orden (id_estado, descripcion) VALUES (2, 'En producción');
INSERT INTO estado_orden (id_estado, descripcion) VALUES (3, 'Lista');
INSERT INTO estado_orden (id_estado, descripcion) VALUES (4, 'Retirada');
