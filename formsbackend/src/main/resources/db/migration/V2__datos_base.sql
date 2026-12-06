-- =====================================================================
-- LuckyRQ - Datos base que necesita el sistema para funcionar.
-- =====================================================================

INSERT INTO rol (nombre) VALUES ('ANALISTA'), ('COORDINADOR'), ('DESARROLLADOR');

INSERT INTO correlativo (tipo, ultimo) VALUES ('RQ', 0), ('INCIDENCIA', 0);

-- Catálogos iniciales (el coordinador puede mantenerlos desde /api/catalogos).
INSERT INTO pais (nombre) VALUES ('Perú'), ('Ecuador'), ('Colombia');

INSERT INTO direccion (nombre) VALUES
    ('Dirección Comercial'),
    ('Dirección de Operaciones'),
    ('Dirección de Marketing');

INSERT INTO gerente_ic (nombre) VALUES
    ('Gerencia IC Canal Moderno'),
    ('Gerencia IC Canal Tradicional'),
    ('Gerencia IC Regional');

INSERT INTO cuenta (nombre) VALUES
    ('Cuenta Consumo Masivo'),
    ('Cuenta Bebidas'),
    ('Cuenta Cuidado Personal');

INSERT INTO canal (nombre) VALUES
    ('AASS'),
    ('Mayoristas'),
    ('Bodegas');

-- Coordinador inicial. Contraseña: Lucky2026!  (cambiarla en producción)
INSERT INTO usuario (nombres, apellidos, email, password_hash, rol_id, activo, fecha_creacion)
VALUES ('Coordinador', 'LuckyRQ', 'coordinador@luckyrq.test',
        '$2a$10$VW8GCpY8/PtzRRtBHIGV6OYtxBo.N8nsxmiStBHyS8AmC.l8nmtHK',
        (SELECT id FROM rol WHERE nombre = 'COORDINADOR'), TRUE, CURRENT_TIMESTAMP);
