-- ============================================================
-- AUTOEXPERT - Esquema inicial
-- ============================================================

CREATE TABLE roles (
    id          BIGSERIAL PRIMARY KEY,
    nombre      VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE usuarios (
    id              BIGSERIAL PRIMARY KEY,
    nombre          VARCHAR(120) NOT NULL,
    email           VARCHAR(120) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    rol_id          BIGINT NOT NULL REFERENCES roles(id),
    activo          BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE vehiculos (
    id          BIGSERIAL PRIMARY KEY,
    placa       VARCHAR(20) NOT NULL UNIQUE,
    marca       VARCHAR(80) NOT NULL,
    modelo      VARCHAR(80) NOT NULL,
    anio        INT,
    kilometraje INT,
    propietario VARCHAR(150),
    usuario_id  BIGINT REFERENCES usuarios(id),
    fecha_registro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE sintomas (
    id          BIGSERIAL PRIMARY KEY,
    codigo      VARCHAR(40) NOT NULL UNIQUE,
    nombre      VARCHAR(150) NOT NULL,
    descripcion TEXT,
    categoria   VARCHAR(80)
);

CREATE TABLE reglas (
    id              BIGSERIAL PRIMARY KEY,
    nombre          VARCHAR(150) NOT NULL,
    descripcion     TEXT,
    diagnostico     TEXT NOT NULL,
    recomendacion   TEXT NOT NULL,
    prioridad       INT NOT NULL DEFAULT 1,
    activa          BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Condiciones AND: todos los sintomas listados deben estar presentes
CREATE TABLE regla_sintomas (
    regla_id    BIGINT NOT NULL REFERENCES reglas(id) ON DELETE CASCADE,
    sintoma_id  BIGINT NOT NULL REFERENCES sintomas(id) ON DELETE CASCADE,
    PRIMARY KEY (regla_id, sintoma_id)
);

CREATE TABLE diagnosticos (
    id           BIGSERIAL PRIMARY KEY,
    vehiculo_id  BIGINT NOT NULL REFERENCES vehiculos(id),
    usuario_id   BIGINT NOT NULL REFERENCES usuarios(id),
    fecha        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resultado    TEXT NOT NULL,
    explicacion  TEXT NOT NULL
);

CREATE TABLE diagnostico_sintomas (
    diagnostico_id  BIGINT NOT NULL REFERENCES diagnosticos(id) ON DELETE CASCADE,
    sintoma_id      BIGINT NOT NULL REFERENCES sintomas(id),
    PRIMARY KEY (diagnostico_id, sintoma_id)
);

CREATE TABLE diagnostico_reglas (
    diagnostico_id  BIGINT NOT NULL REFERENCES diagnosticos(id) ON DELETE CASCADE,
    regla_id        BIGINT NOT NULL REFERENCES reglas(id),
    PRIMARY KEY (diagnostico_id, regla_id)
);

CREATE INDEX idx_diagnosticos_vehiculo ON diagnosticos(vehiculo_id);
CREATE INDEX idx_diagnosticos_fecha ON diagnosticos(fecha);
CREATE INDEX idx_vehiculos_usuario ON vehiculos(usuario_id);
