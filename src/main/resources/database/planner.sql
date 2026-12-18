-- Planificador de alérgenos: tablas y datos de ejemplo (Oracle).
-- La aplicación ejecuta este script sola al arrancar si las tablas no existen.
-- Cada sentencia termina en punto y coma.

CREATE TABLE alergeno (
    id_alergeno NUMBER(2)    NOT NULL,
    nombre      VARCHAR2(30) NOT NULL,
    CONSTRAINT pk_alergeno PRIMARY KEY (id_alergeno),
    CONSTRAINT uq_alergeno_nombre UNIQUE (nombre)
);

CREATE TABLE producto (
    sku          VARCHAR2(20)  NOT NULL,
    nombre       VARCHAR2(100) NOT NULL,
    minutos_lote NUMBER(4)     NOT NULL,
    activo       NUMBER(1)     DEFAULT 1 NOT NULL,
    CONSTRAINT pk_producto PRIMARY KEY (sku),
    CONSTRAINT uq_producto_nombre UNIQUE (nombre),
    CONSTRAINT ck_producto_minutos CHECK (minutos_lote > 0),
    CONSTRAINT ck_producto_activo CHECK (activo IN (0, 1))
);

CREATE TABLE producto_alergeno (
    sku         VARCHAR2(20) NOT NULL,
    id_alergeno NUMBER(2)    NOT NULL,
    CONSTRAINT pk_producto_alergeno PRIMARY KEY (sku, id_alergeno),
    CONSTRAINT fk_prodaler_producto FOREIGN KEY (sku) REFERENCES producto (sku) ON DELETE CASCADE,
    CONSTRAINT fk_prodaler_alergeno FOREIGN KEY (id_alergeno) REFERENCES alergeno (id_alergeno)
);

CREATE TABLE pedido (
    codigo        VARCHAR2(20) NOT NULL,
    sku           VARCHAR2(20) NOT NULL,
    lotes         NUMBER(4)    NOT NULL,
    fecha_entrega DATE         NOT NULL,
    urgente       NUMBER(1)    DEFAULT 0 NOT NULL,
    hora_despacho VARCHAR2(5),
    estado        VARCHAR2(12) DEFAULT 'PENDIENTE' NOT NULL,
    CONSTRAINT pk_pedido PRIMARY KEY (codigo),
    CONSTRAINT fk_pedido_producto FOREIGN KEY (sku) REFERENCES producto (sku),
    CONSTRAINT ck_pedido_lotes CHECK (lotes > 0),
    CONSTRAINT ck_pedido_urgente CHECK (urgente IN (0, 1)),
    CONSTRAINT ck_pedido_despacho CHECK (urgente = 0 OR hora_despacho IS NOT NULL),
    CONSTRAINT ck_pedido_estado CHECK (estado IN ('PENDIENTE', 'PLANIFICADO'))
);

-- Un plan por fecha. sku_partida vacío: la línea partió limpia.
CREATE TABLE plan_turno (
    fecha_plan         DATE         NOT NULL,
    sku_partida        VARCHAR2(20),
    minutos_produccion NUMBER(5)    NOT NULL,
    minutos_limpieza   NUMBER(5)    NOT NULL,
    CONSTRAINT pk_plan_turno PRIMARY KEY (fecha_plan),
    CONSTRAINT fk_plan_partida FOREIGN KEY (sku_partida) REFERENCES producto (sku)
);

-- La cola del plan: un pedido está en un solo plan.
CREATE TABLE detalle_plan (
    fecha_plan    DATE         NOT NULL,
    posicion      NUMBER(3)    NOT NULL,
    codigo_pedido VARCHAR2(20) NOT NULL,
    CONSTRAINT pk_detalle_plan PRIMARY KEY (fecha_plan, posicion),
    CONSTRAINT uq_detalle_pedido UNIQUE (codigo_pedido),
    CONSTRAINT fk_detalle_plan FOREIGN KEY (fecha_plan) REFERENCES plan_turno (fecha_plan) ON DELETE CASCADE,
    CONSTRAINT fk_detalle_pedido FOREIGN KEY (codigo_pedido) REFERENCES pedido (codigo)
);

INSERT INTO alergeno VALUES (1, 'Leche');
INSERT INTO alergeno VALUES (2, 'Huevo');
INSERT INTO alergeno VALUES (3, 'Maní');
INSERT INTO alergeno VALUES (4, 'Soya');
INSERT INTO alergeno VALUES (5, 'Gluten');

INSERT INTO producto VALUES ('GAL-001', 'Galleta de Agua Clásica', 60, 1);
INSERT INTO producto VALUES ('GAL-002', 'Galleta de Agua Integral', 60, 1);
INSERT INTO producto VALUES ('GAL-003', 'Galleta con Leche', 45, 1);
INSERT INTO producto VALUES ('GAL-004', 'Galleta con Leche y Maní', 50, 1);
INSERT INTO producto VALUES ('GAL-005', 'Galleta con Leche y Chocolate', 45, 1);
INSERT INTO producto VALUES ('GAL-006', 'Galleta de Avena y Huevo', 55, 1);
INSERT INTO producto VALUES ('GAL-007', 'Galleta de Soya', 40, 0);

INSERT INTO producto_alergeno VALUES ('GAL-003', 1);
INSERT INTO producto_alergeno VALUES ('GAL-004', 1);
INSERT INTO producto_alergeno VALUES ('GAL-004', 3);
INSERT INTO producto_alergeno VALUES ('GAL-005', 1);
INSERT INTO producto_alergeno VALUES ('GAL-006', 2);
INSERT INTO producto_alergeno VALUES ('GAL-006', 5);
INSERT INTO producto_alergeno VALUES ('GAL-007', 4);

-- Los pedidos del ejemplo del caso, con entrega desde mañana para que no salgan atrasados.
INSERT INTO pedido VALUES ('P-101', 'GAL-001', 2, TRUNC(SYSDATE) + 1, 0, NULL, 'PENDIENTE');
INSERT INTO pedido VALUES ('P-102', 'GAL-003', 2, TRUNC(SYSDATE) + 1, 0, NULL, 'PENDIENTE');
INSERT INTO pedido VALUES ('P-103', 'GAL-004', 1, TRUNC(SYSDATE) + 1, 1, '11:00', 'PENDIENTE');
INSERT INTO pedido VALUES ('P-104', 'GAL-002', 1, TRUNC(SYSDATE) + 1, 0, NULL, 'PENDIENTE');
INSERT INTO pedido VALUES ('P-105', 'GAL-001', 3, TRUNC(SYSDATE) + 2, 0, NULL, 'PENDIENTE');
INSERT INTO pedido VALUES ('P-106', 'GAL-006', 1, TRUNC(SYSDATE) + 2, 0, NULL, 'PENDIENTE');
INSERT INTO pedido VALUES ('P-107', 'GAL-005', 1, TRUNC(SYSDATE) + 3, 1, '10:00', 'PENDIENTE');
