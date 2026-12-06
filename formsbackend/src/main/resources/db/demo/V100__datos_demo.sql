-- =====================================================================
-- LuckyRQ - Datos de demostración para desarrollo y pruebas.
-- Se cargan solo si spring.flyway.locations incluye classpath:db/demo
-- (activo por defecto; en producción usar FLYWAY_LOCATIONS=classpath:db/migration).
-- Contraseña de todos los usuarios: Lucky2026!
-- =====================================================================

INSERT INTO usuario (nombres, apellidos, email, password_hash, rol_id, activo, fecha_creacion) VALUES
    ('Ana', 'Analista', 'analista1@luckyrq.test',
     '$2a$10$VW8GCpY8/PtzRRtBHIGV6OYtxBo.N8nsxmiStBHyS8AmC.l8nmtHK',
     (SELECT id FROM rol WHERE nombre = 'ANALISTA'), TRUE, CURRENT_TIMESTAMP),
    ('Beto', 'Analista', 'analista2@luckyrq.test',
     '$2a$10$VW8GCpY8/PtzRRtBHIGV6OYtxBo.N8nsxmiStBHyS8AmC.l8nmtHK',
     (SELECT id FROM rol WHERE nombre = 'ANALISTA'), TRUE, CURRENT_TIMESTAMP),
    ('Dario', 'Desarrollador', 'dev1@luckyrq.test',
     '$2a$10$VW8GCpY8/PtzRRtBHIGV6OYtxBo.N8nsxmiStBHyS8AmC.l8nmtHK',
     (SELECT id FROM rol WHERE nombre = 'DESARROLLADOR'), TRUE, CURRENT_TIMESTAMP),
    ('Elena', 'Desarrolladora', 'dev2@luckyrq.test',
     '$2a$10$VW8GCpY8/PtzRRtBHIGV6OYtxBo.N8nsxmiStBHyS8AmC.l8nmtHK',
     (SELECT id FROM rol WHERE nombre = 'DESARROLLADOR'), TRUE, CURRENT_TIMESTAMP),
    ('Ines', 'Inactiva', 'inactivo@luckyrq.test',
     '$2a$10$VW8GCpY8/PtzRRtBHIGV6OYtxBo.N8nsxmiStBHyS8AmC.l8nmtHK',
     (SELECT id FROM rol WHERE nombre = 'ANALISTA'), FALSE, CURRENT_TIMESTAMP);

-- RQ-0001: pendiente, sin asignar.
INSERT INTO requerimiento (codigo, tipo, plataforma, descripcion, pais_id, direccion_id, gerente_ic_id,
                           cuenta_id, canal_id, solicitante_id, responsable_id, estado, prioridad,
                           dias_desarrollo, fecha_inicio, fecha_fin, copia_correo, fecha_registro,
                           fecha_actualizacion)
VALUES ('RQ-0001', 'RQ', 'WEB', 'Agregar el filtro por canal en el reporte de quiebres de stock.',
        (SELECT id FROM pais WHERE nombre = 'Perú'),
        (SELECT id FROM direccion WHERE nombre = 'Dirección Comercial'),
        (SELECT id FROM gerente_ic WHERE nombre = 'Gerencia IC Canal Moderno'),
        (SELECT id FROM cuenta WHERE nombre = 'Cuenta Consumo Masivo'),
        (SELECT id FROM canal WHERE nombre = 'AASS'),
        (SELECT id FROM usuario WHERE email = 'analista1@luckyrq.test'),
        NULL, 'PENDIENTE', NULL, NULL, NULL, NULL, FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- RQ-0002: asignado a dev1 y en proceso.
INSERT INTO requerimiento (codigo, tipo, plataforma, descripcion, pais_id, direccion_id, gerente_ic_id,
                           cuenta_id, canal_id, solicitante_id, responsable_id, estado, prioridad,
                           dias_desarrollo, fecha_inicio, fecha_fin, copia_correo, fecha_registro,
                           fecha_actualizacion)
VALUES ('RQ-0002', 'RQ', 'APP', 'Mostrar la foto del exhibidor en el detalle de la visita.',
        (SELECT id FROM pais WHERE nombre = 'Perú'),
        (SELECT id FROM direccion WHERE nombre = 'Dirección de Operaciones'),
        (SELECT id FROM gerente_ic WHERE nombre = 'Gerencia IC Canal Tradicional'),
        (SELECT id FROM cuenta WHERE nombre = 'Cuenta Bebidas'),
        (SELECT id FROM canal WHERE nombre = 'Bodegas'),
        (SELECT id FROM usuario WHERE email = 'analista1@luckyrq.test'),
        (SELECT id FROM usuario WHERE email = 'dev1@luckyrq.test'),
        'EN_PROCESO', 'ALTA', 3, CURRENT_DATE, CURRENT_DATE + 3, FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- INC-0001: incidencia de otro analista, pendiente.
INSERT INTO requerimiento (codigo, tipo, plataforma, descripcion, pais_id, direccion_id, gerente_ic_id,
                           cuenta_id, canal_id, solicitante_id, responsable_id, estado, prioridad,
                           dias_desarrollo, fecha_inicio, fecha_fin, copia_correo, fecha_registro,
                           fecha_actualizacion)
VALUES ('INC-0001', 'INCIDENCIA', 'ERP', 'Error al exportar el reporte de precios.',
        (SELECT id FROM pais WHERE nombre = 'Ecuador'),
        (SELECT id FROM direccion WHERE nombre = 'Dirección Comercial'),
        (SELECT id FROM gerente_ic WHERE nombre = 'Gerencia IC Regional'),
        (SELECT id FROM cuenta WHERE nombre = 'Cuenta Cuidado Personal'),
        (SELECT id FROM canal WHERE nombre = 'Mayoristas'),
        (SELECT id FROM usuario WHERE email = 'analista2@luckyrq.test'),
        NULL, 'PENDIENTE', NULL, NULL, NULL, NULL, FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

UPDATE correlativo SET ultimo = 2 WHERE tipo = 'RQ';
UPDATE correlativo SET ultimo = 1 WHERE tipo = 'INCIDENCIA';

INSERT INTO historial_estado (requerimiento_id, estado_anterior, estado_nuevo, usuario_id, observacion, fecha_cambio)
SELECT r.id, NULL, 'PENDIENTE', r.solicitante_id, 'Registro del requerimiento.', r.fecha_registro
FROM requerimiento r;

INSERT INTO historial_estado (requerimiento_id, estado_anterior, estado_nuevo, usuario_id, observacion, fecha_cambio)
VALUES ((SELECT id FROM requerimiento WHERE codigo = 'RQ-0002'), 'PENDIENTE', 'EN_PROCESO',
        (SELECT id FROM usuario WHERE email = 'coordinador@luckyrq.test'),
        'Asignado a Dario Desarrollador.', CURRENT_TIMESTAMP);
