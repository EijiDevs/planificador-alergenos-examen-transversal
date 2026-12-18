-- Planificador de alérgenos: datos de prueba del caso (Oracle).
-- La aplicación ejecuta este script sola, después de schema.sql, cuando crea las tablas.
-- Las fechas se calculan desde el día en que se crea la base, así que sirve cualquier día.
-- Cada sentencia termina en punto y coma.

-- Catálogo: los productos del caso, más uno que muestra el cambio rápido (Leche y Chocolate),
-- uno que muestra el lavado de leche a huevo (Avena y Huevo) y uno desactivado (Soya).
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

-- Plan ya confirmado para hoy, que termina con Galleta de Agua Clásica: es el arrastre de mañana,
-- así el ejemplo 4.1 del caso da sus cifras al planificar mañana. Línea limpia al partir:
-- P-090 sin limpieza (60 min) y P-091 con cambio rápido (15 + 120 min).
INSERT INTO pedido VALUES ('P-090', 'GAL-002', 1, TRUNC(SYSDATE), 0, NULL, 'PLANIFICADO');
INSERT INTO pedido VALUES ('P-091', 'GAL-001', 2, TRUNC(SYSDATE), 0, NULL, 'PLANIFICADO');
INSERT INTO plan_turno VALUES (TRUNC(SYSDATE), NULL, 180, 15);
INSERT INTO detalle_plan VALUES (TRUNC(SYSDATE), 1, 'P-090');
INSERT INTO detalle_plan VALUES (TRUNC(SYSDATE), 2, 'P-091');

-- Pendiente con entrega de ayer: aparece ATRASADO.
INSERT INTO pedido VALUES ('P-100', 'GAL-003', 1, TRUNC(SYSDATE) - 1, 0, NULL, 'PENDIENTE');

-- Los cuatro pedidos del ejemplo 4.1 del caso, para mañana, con P-103 urgente a las 11:00.
INSERT INTO pedido VALUES ('P-101', 'GAL-001', 2, TRUNC(SYSDATE) + 1, 0, NULL, 'PENDIENTE');
INSERT INTO pedido VALUES ('P-102', 'GAL-003', 2, TRUNC(SYSDATE) + 1, 0, NULL, 'PENDIENTE');
INSERT INTO pedido VALUES ('P-103', 'GAL-004', 1, TRUNC(SYSDATE) + 1, 1, '11:00', 'PENDIENTE');
INSERT INTO pedido VALUES ('P-104', 'GAL-002', 1, TRUNC(SYSDATE) + 1, 0, NULL, 'PENDIENTE');

-- Para planificar pasado mañana: uno con huevo y uno urgente con leche.
INSERT INTO pedido VALUES ('P-105', 'GAL-006', 1, TRUNC(SYSDATE) + 2, 0, NULL, 'PENDIENTE');
INSERT INTO pedido VALUES ('P-106', 'GAL-005', 1, TRUNC(SYSDATE) + 2, 1, '10:00', 'PENDIENTE');
