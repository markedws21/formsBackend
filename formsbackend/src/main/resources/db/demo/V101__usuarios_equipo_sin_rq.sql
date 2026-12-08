TRUNCATE notificacion, comentario, adjunto, historial_estado, requerimiento RESTART IDENTITY;

UPDATE correlativo SET ultimo = 0;

UPDATE usuario SET nombres = 'MARK EDWARD', apellidos = 'ESPINOZA ROJAS', email = 'coordinador@luckyrq.test',
                   rol_id = (SELECT id FROM rol WHERE nombre = 'COORDINADOR'), activo = TRUE
 WHERE id = 1;
UPDATE usuario SET nombres = 'Mark', apellidos = 'Analista', email = 'analista1@luckyrq.test',
                   rol_id = (SELECT id FROM rol WHERE nombre = 'ANALISTA'), activo = TRUE
 WHERE id = 2;
UPDATE usuario SET nombres = 'Joseph', apellidos = 'Villena', email = 'analista2@luckyrq.test',
                   rol_id = (SELECT id FROM rol WHERE nombre = 'ANALISTA'), activo = TRUE
 WHERE id = 3;
UPDATE usuario SET nombres = 'Julian', apellidos = 'Desarrollador', email = 'dev1@luckyrq.test',
                   rol_id = (SELECT id FROM rol WHERE nombre = 'DESARROLLADOR'), activo = TRUE
 WHERE id = 4;
UPDATE usuario SET nombres = 'Roberto', apellidos = 'Reginaldo', email = 'dev2@luckyrq.test',
                   rol_id = (SELECT id FROM rol WHERE nombre = 'DESARROLLADOR'), activo = TRUE
 WHERE id = 5;
UPDATE usuario SET nombres = 'pruebaxdxdx', apellidos = 'Inactiva', email = 'dev3@luckyrq.test',
                   rol_id = (SELECT id FROM rol WHERE nombre = 'ANALISTA'), activo = FALSE
 WHERE id = 6;
