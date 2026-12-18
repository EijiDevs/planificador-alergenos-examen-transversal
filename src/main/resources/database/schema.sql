-- Planificador de alérgenos: tablas y catálogo de alérgenos (Oracle).
-- La aplicación ejecuta este script sola al arrancar si las tablas no existen, y después seed.sql.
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

-- Los alérgenos que reconoce la fábrica.
INSERT INTO alergeno VALUES (1, 'Leche');
INSERT INTO alergeno VALUES (2, 'Huevo');
INSERT INTO alergeno VALUES (3, 'Maní');
INSERT INTO alergeno VALUES (4, 'Soya');
INSERT INTO alergeno VALUES (5, 'Gluten');
