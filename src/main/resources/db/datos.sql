-- =========================================================
-- Datos de ejemplo (36 registros). Solo se cargan si la base está vacía.
-- Nombres y teléfonos ficticios.
-- =========================================================
INSERT INTO tecnico (codigo, nombre, telefono) VALUES
 ('TEC-001', 'Carlos Mejía',      '9876-5432'),
 ('TEC-002', 'Ana Lucía Paz',     '3312-4455'),
 ('TEC-003', 'José Ramírez',      '8801-2233'),
 ('TEC-004', 'María Fernanda Ruiz','9654-7788'),
 ('TEC-005', 'Luis Alberto Cruz', '3190-6677'),
 ('TEC-006', 'Karla Henríquez',   '9922-1100');

INSERT INTO estacion (codigo, nombre, latitud, longitud, ciudad, colonia, referencia, tecnico_codigo) VALUES
 ('EST-01', 'Atlántico Circunvalación', 15.5042, -88.0250, 'San Pedro Sula', 'Col. Trejo',          'Frente a centro comercial', 'TEC-001'),
 ('EST-02', 'Atlántico Puerto Cortés',  15.8256, -87.9297, 'Puerto Cortés',  'Barrio El Centro',    'Salida a Omoa',             'TEC-002'),
 ('EST-03', 'Atlántico Choloma',        15.6144, -87.9530, 'Choloma',        'Col. López Arellano', 'Carretera CA-5',            'TEC-003'),
 ('EST-04', 'Atlántico Villanueva',     15.3167, -88.0000, 'Villanueva',     'Barrio El Centro',    'Desvío a Pimienta',         'TEC-001'),
 ('EST-05', 'Atlántico La Ceiba',       15.7597, -86.7822, 'La Ceiba',       'Barrio La Isla',      'Bulevar 15 de Septiembre',  'TEC-004'),
 ('EST-06', 'Atlántico Tela',           15.7769, -87.4600, 'Tela',           'Barrio Venecia',      'Entrada principal',         'TEC-005');

INSERT INTO equipo (codigo, nombre, marca, tipo, operativo, horas_uso, estacion_codigo, mangueras, tipo_combustible, presion_psi, potencia_kw) VALUES
 ('EQ-0001', 'Bomba isla 1',          'Wayne',     'BOMBA_COMBUSTIBLE',   1, 3200, 'EST-01', 4, 'Súper',   NULL, NULL),
 ('EQ-0002', 'Bomba isla 2',          'Gilbarco',  'BOMBA_COMBUSTIBLE',   0, 6100, 'EST-01', 6, 'Diésel',  NULL, NULL),
 ('EQ-0003', 'Compresor de llantas',  'Campbell',  'COMPRESOR',           1, 1500, 'EST-01', NULL, NULL,   125,  NULL),
 ('EQ-0004', 'Bomba principal',       'Tokheim',   'BOMBA_COMBUSTIBLE',   1, 2100, 'EST-02', 2, 'Regular', NULL, NULL),
 ('EQ-0005', 'Compresor taller',      'Ingersoll', 'COMPRESOR',           1, 5400, 'EST-02', NULL, NULL,   175,  NULL),
 ('EQ-0006', 'Bomba isla 1',          'Wayne',     'BOMBA_COMBUSTIBLE',   1,  800, 'EST-03', 4, 'Regular', NULL, NULL),
 ('EQ-0007', 'Generador respaldo',    'Caterpillar','GENERADOR_ELECTRICO',0, 7200, 'EST-03', NULL, NULL,   NULL, 60),
 ('EQ-0008', 'Bomba isla 1',          'Gilbarco',  'BOMBA_COMBUSTIBLE',   1, 4300, 'EST-04', 3, 'Súper',   NULL, NULL),
 ('EQ-0009', 'Generador principal',   'Cummins',   'GENERADOR_ELECTRICO', 1, 2500, 'EST-04', NULL, NULL,   NULL, 100),
 ('EQ-0010', 'Compresor aire',        'Campbell',  'COMPRESOR',           1,  950, 'EST-05', NULL, NULL,   150,  NULL),
 ('EQ-0011', 'Generador respaldo',    'Kohler',    'GENERADOR_ELECTRICO', 1, 3900, 'EST-05', NULL, NULL,   NULL, 45),
 ('EQ-0012', 'Bomba isla 2',          'Tokheim',   'BOMBA_COMBUSTIBLE',   1, 1200, 'EST-06', 2, 'Diésel',  NULL, NULL);

INSERT INTO ticket (equipo_codigo, tecnico_codigo, descripcion, prioridad, estado, fecha) VALUES
 ('EQ-0002', 'TEC-002', 'La bomba no despacha diésel y marca error E-14',          'ALTA',  'EN_PROCESO', '2026-11-02 08:15'),
 ('EQ-0005', 'TEC-003', 'El compresor hace ruido metálico al arrancar',            'MEDIA', 'ABIERTO',    '2026-11-05 10:40'),
 ('EQ-0001', 'TEC-001', 'Fuga leve en la manguera 3 de la isla 1',                 'BAJA',  'CERRADO',    '2026-10-20 14:05'),
 ('EQ-0007', 'TEC-004', 'Generador no arranca durante el corte de energía',        'ALTA',  'ABIERTO',    '2026-11-10 19:30'),
 ('EQ-0010', 'TEC-001', 'Manómetro del compresor marca lecturas erráticas',        'MEDIA', 'CERRADO',    '2026-10-28 09:00'),
 ('EQ-0011', 'TEC-005', 'Revisión de nivel de aceite y filtro del generador',      'BAJA',  'EN_PROCESO', '2026-11-12 07:50');

INSERT INTO registro_atencion (ticket_numero, fecha, detalle, horas, repuestos) VALUES
 (1, '2026-11-02', 'Diagnóstico inicial: falla en tarjeta de control',      2.0, ''),
 (3, '2026-10-21', 'Se reemplazó abrazadera de la manguera 3',               1.5, 'Abrazadera 3/4'),
 (3, '2026-10-22', 'Prueba de presión sin fugas. Cierre del ticket',         0.5, ''),
 (5, '2026-10-29', 'Se cambió manómetro dañado',                             1.0, 'Manómetro 0-200 PSI'),
 (5, '2026-10-29', 'Calibración y prueba final. Cierre del ticket',          0.75, ''),
 (6, '2026-11-12', 'Cambio de aceite realizado, falta filtro de aire',       1.5, 'Aceite 15W-40 (2 gal)');
