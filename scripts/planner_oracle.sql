CREATE TABLE product (
    sku               VARCHAR2(20)  NOT NULL,
    name              VARCHAR2(100) NOT NULL,
    minutes_per_batch NUMBER(4)     NOT NULL,
    active            NUMBER(1)     DEFAULT 1 NOT NULL,
    milk              NUMBER(1)     DEFAULT 0 NOT NULL,
    egg               NUMBER(1)     DEFAULT 0 NOT NULL,
    peanut            NUMBER(1)     DEFAULT 0 NOT NULL,
    soy               NUMBER(1)     DEFAULT 0 NOT NULL,
    gluten            NUMBER(1)     DEFAULT 0 NOT NULL,
    CONSTRAINT pk_product PRIMARY KEY (sku),
    CONSTRAINT uq_product_name UNIQUE (name),
    CONSTRAINT ck_product_minutes CHECK (minutes_per_batch > 0)
);

CREATE TABLE customer_order (                      -- ORDER es palabra reservada
    code          VARCHAR2(20) NOT NULL,
    sku           VARCHAR2(20) NOT NULL,
    batches       NUMBER(4)    NOT NULL,
    delivery_date DATE         NOT NULL,
    urgent        NUMBER(1)    DEFAULT 0 NOT NULL,
    dispatch_time VARCHAR2(5),                     -- 'HH:MM'
    status        VARCHAR2(10) DEFAULT 'PENDING' NOT NULL,
    CONSTRAINT pk_customer_order PRIMARY KEY (code),
    CONSTRAINT fk_order_product FOREIGN KEY (sku) REFERENCES product (sku),
    CONSTRAINT ck_order_batches CHECK (batches > 0),
    CONSTRAINT ck_order_status CHECK (status IN ('PENDING', 'PLANNED')),
    CONSTRAINT ck_order_urgent CHECK (urgent = 0 OR dispatch_time IS NOT NULL)
);

CREATE TABLE shift_plan (
    plan_date          DATE        NOT NULL,       -- un plan por fecha
    starting_sku       VARCHAR2(20),               -- NULL = línea limpia
    production_minutes NUMBER(5)   NOT NULL,
    cleaning_minutes   NUMBER(5)   NOT NULL,
    total_minutes      NUMBER(5)   NOT NULL,
    CONSTRAINT pk_shift_plan PRIMARY KEY (plan_date),
    CONSTRAINT fk_plan_starting FOREIGN KEY (starting_sku) REFERENCES product (sku)
);

CREATE TABLE plan_item (                           -- la secuencia de la cola
    plan_date  DATE         NOT NULL,
    seq_no     NUMBER(3)    NOT NULL,
    order_code VARCHAR2(20) NOT NULL,
    CONSTRAINT pk_plan_item PRIMARY KEY (plan_date, seq_no),
    CONSTRAINT uq_plan_item_order UNIQUE (order_code),   -- un pedido no puede estar en dos planes
    CONSTRAINT fk_item_plan FOREIGN KEY (plan_date) REFERENCES shift_plan (plan_date) ON DELETE CASCADE,
    CONSTRAINT fk_item_order FOREIGN KEY (order_code) REFERENCES customer_order (code)
);

-- Datos de las capturas: sku, nombre, min, activo, leche, huevo, maní, soya, gluten
INSERT INTO product VALUES ('GAL-001', 'Galleta de Agua Clásica',       60, 1, 0, 0, 0, 0, 0);
INSERT INTO product VALUES ('GAL-002', 'Galleta de Agua Integral',      60, 1, 0, 0, 0, 0, 1);
INSERT INTO product VALUES ('GAL-003', 'Galleta con Leche',             45, 1, 1, 0, 0, 0, 0);
INSERT INTO product VALUES ('GAL-004', 'Galleta con Leche y Maní',      50, 1, 1, 0, 1, 0, 0);
INSERT INTO product VALUES ('GAL-005', 'Galleta con Leche y Chocolate', 45, 1, 1, 0, 0, 0, 0);
INSERT INTO product VALUES ('GAL-006', 'Galleta de Avena y Huevo',      55, 1, 0, 1, 0, 0, 1);
INSERT INTO product VALUES ('GAL-007', 'Galleta de Soya',               40, 0, 0, 0, 0, 1, 0);

INSERT INTO customer_order VALUES ('P-100', 'GAL-003', 1, DATE '2026-12-14', 0, NULL,    'PENDING');
INSERT INTO customer_order VALUES ('P-101', 'GAL-001', 2, DATE '2026-12-15', 0, NULL,    'PENDING');
INSERT INTO customer_order VALUES ('P-102', 'GAL-003', 2, DATE '2026-12-15', 0, NULL,    'PENDING');
INSERT INTO customer_order VALUES ('P-103', 'GAL-004', 1, DATE '2026-12-15', 1, '11:00', 'PENDING');
INSERT INTO customer_order VALUES ('P-104', 'GAL-002', 1, DATE '2026-12-15', 0, NULL,    'PENDING');
INSERT INTO customer_order VALUES ('P-105', 'GAL-001', 3, DATE '2026-12-16', 0, NULL,    'PENDING');
INSERT INTO customer_order VALUES ('P-106', 'GAL-003', 2, DATE '2026-12-16', 1, '10:00', 'PENDING');
INSERT INTO customer_order VALUES ('P-107', 'GAL-005', 1, DATE '2026-12-17', 0, NULL,    'PENDING');
COMMIT;