-- =========================================================
-- MantenPro - Combustibles del Atlántico
-- Script de creación de la base de datos SQLite
-- =========================================================
PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS tecnico (
    codigo      TEXT PRIMARY KEY,
    nombre      TEXT NOT NULL,
    telefono    TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS estacion (
    codigo          TEXT PRIMARY KEY,
    nombre          TEXT NOT NULL,
    latitud         REAL NOT NULL CHECK (latitud BETWEEN 12.9 AND 17.5),
    longitud        REAL NOT NULL CHECK (longitud BETWEEN -89.4 AND -83.1),
    ciudad          TEXT NOT NULL,
    colonia         TEXT NOT NULL,
    referencia      TEXT,
    tecnico_codigo  TEXT NOT NULL REFERENCES tecnico(codigo) ON UPDATE CASCADE ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS equipo (
    codigo            TEXT PRIMARY KEY,
    nombre            TEXT NOT NULL,
    marca             TEXT NOT NULL,
    tipo              TEXT NOT NULL CHECK (tipo IN ('BOMBA_COMBUSTIBLE','COMPRESOR','GENERADOR_ELECTRICO')),
    operativo         INTEGER NOT NULL DEFAULT 1 CHECK (operativo IN (0,1)),
    horas_uso         INTEGER NOT NULL DEFAULT 0 CHECK (horas_uso >= 0),
    estacion_codigo   TEXT NOT NULL REFERENCES estacion(codigo) ON UPDATE CASCADE ON DELETE RESTRICT,
    mangueras         INTEGER,
    tipo_combustible  TEXT,
    presion_psi       INTEGER,
    potencia_kw       REAL
);

CREATE TABLE IF NOT EXISTS ticket (
    numero          INTEGER PRIMARY KEY AUTOINCREMENT,
    equipo_codigo   TEXT NOT NULL REFERENCES equipo(codigo) ON DELETE RESTRICT,
    tecnico_codigo  TEXT NOT NULL REFERENCES tecnico(codigo) ON DELETE RESTRICT,
    descripcion     TEXT NOT NULL CHECK (length(descripcion) >= 10),
    prioridad       TEXT NOT NULL CHECK (prioridad IN ('BAJA','MEDIA','ALTA')),
    estado          TEXT NOT NULL CHECK (estado IN ('ABIERTO','EN_PROCESO','CERRADO')),
    fecha           TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS registro_atencion (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    ticket_numero   INTEGER NOT NULL REFERENCES ticket(numero) ON DELETE CASCADE,
    fecha           TEXT NOT NULL,
    detalle         TEXT NOT NULL,
    horas           REAL NOT NULL CHECK (horas > 0),
    repuestos       TEXT
);

-- Historial de consultas a la API de clima (Open-Meteo)
CREATE TABLE IF NOT EXISTS consulta_clima (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    estacion_codigo  TEXT NOT NULL REFERENCES estacion(codigo) ON UPDATE CASCADE ON DELETE CASCADE,
    fecha_consulta   TEXT NOT NULL,
    hora_api         TEXT,
    temperatura      REAL NOT NULL,
    precipitacion    REAL NOT NULL
);

-- Bitácora de informes enviados a JSONPlaceholder
CREATE TABLE IF NOT EXISTS publicacion_informe (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    ticket_numero    INTEGER NOT NULL REFERENCES ticket(numero) ON DELETE CASCADE,
    metodo           TEXT NOT NULL,
    codigo_http      INTEGER NOT NULL,
    id_remoto        INTEGER,
    fecha            TEXT NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_ticket_estado ON ticket(estado);
CREATE INDEX IF NOT EXISTS idx_equipo_estacion ON equipo(estacion_codigo);
