INSERT INTO pensionado (id, documento, nombre, fecha_nacimiento, mesada, cuenta_abono)
VALUES
    ('P-301', 'CC 41552873', 'Rosa Elvira Cárdenas Peña', DATE '1956-03-14', 3200000, '7300012345'),
    ('P-302', 'CC 17093410', 'Héctor Fabio Lozada Ríos', DATE '1944-08-16', 2100000, '7300020981'),
    ('P-303', 'CC 51877264', 'Luz Marina Ortega Salcedo', DATE '1961-11-30', 6800000, '7300034417'),
    ('P-304', 'CC 19384552', 'Álvaro José Medina Torres', DATE '1950-05-09', 4500000, '7300041130')
ON CONFLICT (id) DO NOTHING;

INSERT INTO libranza (id, pensionado_id, entidad, cuota_mensual, estado, radicada_clave)
VALUES
    ('L-9001', 'P-301', 'Cooperativa Andina', 610000, 'VIGENTE', NULL),
    ('L-9002', 'P-301', 'Banco Meridiano', 285000, 'CANCELADA', NULL),
    ('L-9003', 'P-303', 'Banco Meridiano', 1150000, 'VIGENTE', NULL),
    ('L-9004', 'P-303', 'Fondo Solidario del Magisterio', 420000, 'VIGENTE', NULL),
    ('L-9005', 'P-304', 'Banco Meridiano', 530000, 'RADICADA', 'P-304'),
    ('L-9006', 'P-303', 'Caja Popular', 300000, 'CANCELADA', NULL)
ON CONFLICT (id) DO NOTHING;
