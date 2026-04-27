-- ============================================================
-- AUTOEXPERT - Datos iniciales
-- ============================================================

INSERT INTO roles (nombre) VALUES ('ADMIN'), ('TECNICO');
-- Los usuarios admin y tecnico demo se crean desde DataInitializer usando BCrypt real.

-- Sintomas base
INSERT INTO sintomas (codigo, nombre, descripcion, categoria) VALUES
('S001', 'Motor no enciende', 'El motor no arranca al girar la llave', 'Motor'),
('S002', 'Humo blanco por escape', 'Sale humo blanco del tubo de escape', 'Motor'),
('S003', 'Humo negro por escape', 'Sale humo negro del tubo de escape', 'Motor'),
('S004', 'Ruido al frenar', 'Chirrido o rechinido al presionar el freno', 'Frenos'),
('S005', 'Pedal de freno esponjoso', 'El pedal de freno se siente blando', 'Frenos'),
('S006', 'Bateria descargada', 'La bateria no tiene carga suficiente', 'Electrico'),
('S007', 'Luz check engine encendida', 'Se enciende el testigo de motor', 'Electrico'),
('S008', 'Recalentamiento del motor', 'Temperatura del motor sube en exceso', 'Refrigeracion'),
('S009', 'Fuga de refrigerante', 'Se observa perdida de liquido refrigerante', 'Refrigeracion'),
('S010', 'Vibracion al acelerar', 'El vehiculo vibra al presionar el acelerador', 'Transmision'),
('S011', 'Perdida de potencia', 'El motor pierde potencia al acelerar', 'Motor'),
('S012', 'Consumo excesivo de combustible', 'Aumento anormal en el consumo', 'Motor'),
('S013', 'Ruido en suspension', 'Golpeteo al pasar por baches', 'Suspension'),
('S014', 'Direccion dura', 'Dificultad para girar el volante', 'Direccion');

-- Reglas iniciales del sistema experto
INSERT INTO reglas (nombre, descripcion, diagnostico, recomendacion, prioridad, activa) VALUES
('R01 - Bateria descargada',
 'Motor no enciende + bateria descargada',
 'Posible falla en la bateria o el sistema de carga (alternador).',
 'Revisar nivel de carga de la bateria, terminales y alternador. Reemplazar bateria si es necesario.',
 10, TRUE),
('R02 - Falla en inyeccion',
 'Perdida de potencia + humo negro + check engine',
 'Posible falla en el sistema de inyeccion de combustible o filtro obstruido.',
 'Revisar inyectores, filtro de combustible y escanear codigos OBD-II.',
 8, TRUE),
('R03 - Junta de culata',
 'Humo blanco + recalentamiento',
 'Posible rotura de junta de culata o problema en el sistema de refrigeracion.',
 'Revisar nivel de refrigerante, presion del sistema y realizar prueba de compresion.',
 9, TRUE),
('R04 - Pastillas de freno desgastadas',
 'Ruido al frenar',
 'Desgaste de pastillas de freno.',
 'Inspeccionar y reemplazar pastillas de freno. Verificar estado de discos.',
 7, TRUE),
('R05 - Aire en sistema de frenos',
 'Pedal esponjoso',
 'Presencia de aire en el circuito hidraulico de frenos.',
 'Purgar sistema de frenos y verificar nivel del liquido.',
 7, TRUE),
('R06 - Sistema de refrigeracion',
 'Recalentamiento + fuga de refrigerante',
 'Fuga en el sistema de refrigeracion (radiador, mangueras o bomba de agua).',
 'Inspeccionar radiador, mangueras, bomba de agua y termostato.',
 8, TRUE),
('R07 - Consumo elevado',
 'Consumo excesivo + check engine',
 'Posible falla en sensores (MAF, oxigeno) afectando la mezcla aire/combustible.',
 'Escanear ECU, revisar sensor MAF y sensor de oxigeno.',
 5, TRUE);

-- Asociacion regla - sintomas
-- R01: S001 + S006
INSERT INTO regla_sintomas(regla_id, sintoma_id)
SELECT (SELECT id FROM reglas WHERE nombre LIKE 'R01%'), id FROM sintomas WHERE codigo IN ('S001','S006');

-- R02: S011 + S003 + S007
INSERT INTO regla_sintomas(regla_id, sintoma_id)
SELECT (SELECT id FROM reglas WHERE nombre LIKE 'R02%'), id FROM sintomas WHERE codigo IN ('S011','S003','S007');

-- R03: S002 + S008
INSERT INTO regla_sintomas(regla_id, sintoma_id)
SELECT (SELECT id FROM reglas WHERE nombre LIKE 'R03%'), id FROM sintomas WHERE codigo IN ('S002','S008');

-- R04: S004
INSERT INTO regla_sintomas(regla_id, sintoma_id)
SELECT (SELECT id FROM reglas WHERE nombre LIKE 'R04%'), id FROM sintomas WHERE codigo IN ('S004');

-- R05: S005
INSERT INTO regla_sintomas(regla_id, sintoma_id)
SELECT (SELECT id FROM reglas WHERE nombre LIKE 'R05%'), id FROM sintomas WHERE codigo IN ('S005');

-- R06: S008 + S009
INSERT INTO regla_sintomas(regla_id, sintoma_id)
SELECT (SELECT id FROM reglas WHERE nombre LIKE 'R06%'), id FROM sintomas WHERE codigo IN ('S008','S009');

-- R07: S012 + S007
INSERT INTO regla_sintomas(regla_id, sintoma_id)
SELECT (SELECT id FROM reglas WHERE nombre LIKE 'R07%'), id FROM sintomas WHERE codigo IN ('S012','S007');
