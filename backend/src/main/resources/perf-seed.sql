INSERT INTO pensionado (id, documento, nombre, fecha_nacimiento, mesada, cuenta_abono)
SELECT
    'P-' || (100000 + n)::VARCHAR,
    'TEST' || LPAD(n::VARCHAR, 8, '0'),
    'Pensionado de rendimiento',
    DATE '1960-01-01',
    10000000,
    '9000' || LPAD(n::VARCHAR, 6, '0')
FROM GENERATE_SERIES(0, 74999) AS personas(n)
ON CONFLICT (id) DO NOTHING;

WITH cuotas AS (
    SELECT persona.n, cuota.numero AS numero_cuota
    FROM GENERATE_SERIES(0, 74999) AS persona(n)
    CROSS JOIN LATERAL GENERATE_SERIES(
        1,
        CASE
            WHEN persona.n < 1000 THEN 37
            WHEN persona.n < 42000 THEN 4
            ELSE 3
        END
    ) AS cuota(numero)
), numeradas AS (
    SELECT ROW_NUMBER() OVER (ORDER BY n, numero_cuota) AS secuencia,
           n,
           numero_cuota
    FROM cuotas
)
INSERT INTO libranza (id, pensionado_id, entidad, cuota_mensual, estado, radicada_clave)
SELECT
    'LP-' || LPAD(secuencia::VARCHAR, 9, '0'),
    'P-' || (100000 + n)::VARCHAR,
    CASE WHEN numero_cuota % 2 = 0 THEN 'Fondo de prueba' ELSE 'Entidad de prueba' END,
    10000,
    'VIGENTE',
    NULL
FROM numeradas
ON CONFLICT (id) DO NOTHING;
