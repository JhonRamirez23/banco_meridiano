CREATE SEQUENCE IF NOT EXISTS libranza_codigo_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE IF NOT EXISTS pensionado (
    id VARCHAR(20) PRIMARY KEY,
    documento VARCHAR(30) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    mesada BIGINT NOT NULL,
    cuenta_abono VARCHAR(30) NOT NULL
);

CREATE TABLE IF NOT EXISTS libranza (
    id VARCHAR(30) PRIMARY KEY,
    pensionado_id VARCHAR(20) NOT NULL REFERENCES pensionado(id),
    entidad VARCHAR(120) NOT NULL,
    cuota_mensual BIGINT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    radicada_clave VARCHAR(20)
);

ALTER TABLE libranza ADD COLUMN IF NOT EXISTS monto BIGINT;
ALTER TABLE libranza ADD COLUMN IF NOT EXISTS plazo_meses INTEGER;
ALTER TABLE libranza ADD COLUMN IF NOT EXISTS tasa_ea NUMERIC(5, 2);
ALTER TABLE libranza ADD COLUMN IF NOT EXISTS cuota_credito BIGINT;
ALTER TABLE libranza ADD COLUMN IF NOT EXISTS seguro BIGINT;
ALTER TABLE libranza ADD COLUMN IF NOT EXISTS radicada_en TIMESTAMPTZ;

CREATE INDEX IF NOT EXISTS ix_libranza_pensionado_estado
    ON libranza (pensionado_id, estado);

CREATE UNIQUE INDEX IF NOT EXISTS ux_libranza_radicada_clave
    ON libranza (radicada_clave);
