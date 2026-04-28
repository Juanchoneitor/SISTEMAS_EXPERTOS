-- ============================================================
-- AUTOEXPERT - Mejoras entidades
-- 1) vehiculos.usuario_id -> NOT NULL
-- 2) usuarios.fecha_actualizacion y reglas.fecha_actualizacion
-- 3) sintomas.orden para ordenamiento custom del catalogo
-- ============================================================

-- 1) Asegurar que todo vehiculo tenga un responsable tecnico
UPDATE vehiculos SET usuario_id = (SELECT id FROM usuarios ORDER BY id LIMIT 1)
WHERE usuario_id IS NULL;

ALTER TABLE vehiculos ALTER COLUMN usuario_id SET NOT NULL;

-- 2) Auditoria: fecha de ultima actualizacion
ALTER TABLE usuarios ADD COLUMN fecha_actualizacion TIMESTAMP;
UPDATE usuarios SET fecha_actualizacion = fecha_creacion;
ALTER TABLE usuarios ALTER COLUMN fecha_actualizacion SET NOT NULL;
ALTER TABLE usuarios ALTER COLUMN fecha_actualizacion SET DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE reglas ADD COLUMN fecha_actualizacion TIMESTAMP;
UPDATE reglas SET fecha_actualizacion = fecha_creacion;
ALTER TABLE reglas ALTER COLUMN fecha_actualizacion SET NOT NULL;
ALTER TABLE reglas ALTER COLUMN fecha_actualizacion SET DEFAULT CURRENT_TIMESTAMP;

-- 3) Orden custom del catalogo de sintomas
ALTER TABLE sintomas ADD COLUMN orden INTEGER NOT NULL DEFAULT 0;

-- Inicializar 'orden' usando el id actual para preservar orden existente
UPDATE sintomas SET orden = id;

CREATE INDEX idx_sintomas_orden ON sintomas(orden);
