-- =====================================================================
-- DATOS DE DEMOSTRACION: categorias, 6 eventos publicados y sus zonas
-- =====================================================================
-- Los eventos viven en la base de datos de cada uno, no en git: ejecuta este script
-- despues de Boleteria_Script.sql para tener la cartelera con eventos.
--
-- Se puede ejecutar mas de una vez: no duplica nada (INSERT IGNORE y NOT EXISTS).
-- Las fechas se calculan desde hoy. Si los eventos ya existen, volver a ejecutarlo
-- les RENUEVA la fecha, la imagen y el estado: sirve cuando ya pasaron y desaparecieron del inicio.

USE boleteria;

-- 1. CATEGORIAS (nombre es UNIQUE: INSERT IGNORE no repite las que ya existen)
INSERT IGNORE INTO categorias (nombre, descripcion, estado) VALUES
  ('Concierto', 'Música en vivo: festivales, bandas y orquestas', TRUE),
  ('Deporte',   'Partidos, carreras y competencias',            TRUE),
  ('Comedia',   'Stand-up e improvisación',                     TRUE),
  ('Cine',      'Funciones especiales y al aire libre',         TRUE);

-- 2. EVENTOS (los crea el usuario "coordinador", que es TRABAJADOR en los datos de prueba)
--    Tabla temporal: la usan el INSERT y el UPDATE de abajo, y desaparece al cerrar la conexion
--    Columnas definidas a mano y no con CREATE ... AS SELECT: asi toman la collation de la base
--    (la de las demas tablas). Si no, MySQL se niega a comparar los nombres (error 1267).
DROP TEMPORARY TABLE IF EXISTS demo_eventos;
CREATE TEMPORARY TABLE demo_eventos (
  nombre      VARCHAR(150),
  categoria   VARCHAR(80),
  descripcion TEXT,
  lugar       VARCHAR(150),
  direccion   VARCHAR(255),
  dias        INT,
  hora        VARCHAR(5),
  imagen      VARCHAR(255)
);
INSERT INTO demo_eventos VALUES
  ('Festival Rock en el Parque', 'Concierto',
   'Seis bandas nacionales en una sola noche, con zona de comida y food trucks.',
   'Parque de la Exposición', 'Av. 28 de Julio, Cercado de Lima', 7, '20:00', 'img/banner/concierto-nocturno-lima.png'),
  ('Clásico de fútbol: final de temporada', 'Deporte',
   'El partido que define al campeón del año. Puertas abiertas dos horas antes.',
   'Estadio Nacional', 'Calle José Díaz s/n, Lima', 9, '15:30', 'img/banner/banner02.png'),
  ('Noche de stand-up', 'Comedia',
   'Cuatro comediantes, una hora y media de humor para mayores de 16 años.',
   'Centro de Convenciones', 'Av. José Larco 1150, Miraflores', 13, '21:00', 'img/banner/banner04.png'),
  ('Cine bajo las estrellas', 'Cine',
   'Función al aire libre de un clásico familiar. Trae tu manta; hay sillas limitadas.',
   'Parque Kennedy', 'Av. Diagonal, Miraflores', 15, '19:00', 'img/banner/cine-bajo-las-estrellas.png'),
  ('Concierto sinfónico de gala', 'Concierto',
   'La orquesta y el coro interpretan obras clásicas y populares.',
   'Gran Teatro Nacional', 'Av. Javier Prado Este 2225, San Borja', 17, '19:30', 'img/banner/banner01.png'),
  ('Corrida 10K de fin de año', 'Deporte',
   'Recorrido junto al mar con hidratación cada 2.5 km y medalla para quienes terminen.',
   'Circuito de playas, Costa Verde', 'Bajada Balta, Miraflores', 23, '06:30', 'img/banner/carrera.png');

-- 2a. Los que faltan se crean
INSERT INTO eventos (id_categoria, id_usuario, nombre, descripcion, lugar, direccion, fecha_evento, imagen, estado)
SELECT c.id_categoria, u.id_usuario, d.nombre, d.descripcion, d.lugar, d.direccion,
       DATE_ADD(CURDATE(), INTERVAL d.dias DAY) + INTERVAL d.hora HOUR_MINUTE,
       d.imagen, 'PUBLICADO'
FROM demo_eventos d
INNER JOIN categorias c ON c.nombre = d.categoria
INNER JOIN usuarios u ON u.usuario = 'coordinador'
WHERE NOT EXISTS (SELECT 1 FROM eventos e WHERE e.nombre = d.nombre);

-- 2b. Los que ya existian se renuevan: fecha desde hoy, imagen y PUBLICADO
--     (sin esto, a los pocos dias quedarian en el pasado y el inicio dejaria de mostrarlos)
UPDATE eventos e
INNER JOIN demo_eventos d ON d.nombre = e.nombre
SET e.fecha_evento = DATE_ADD(CURDATE(), INTERVAL d.dias DAY) + INTERVAL d.hora HOUR_MINUTE,
    e.imagen = d.imagen,
    e.estado = 'PUBLICADO'
-- Workbench trae activado "safe update mode": rechaza un UPDATE que no filtre por una columna clave
WHERE e.id_evento > 0;

DROP TEMPORARY TABLE demo_eventos;

-- 3. ZONAS ((id_evento, nombre) es UNIQUE: INSERT IGNORE no repite las que ya existen)
--    Pensadas para mostrar cada etiqueta de la tarjeta:
--    Fútbol suma 18 entradas -> "Últimas entradas"; Cine cuesta 0 -> "Gratis".
INSERT IGNORE INTO tickets (id_evento, nombre, descripcion, precio, stock)
SELECT e.id_evento, z.zona, z.descripcion, z.precio, z.stock
FROM (
  SELECT 'Festival Rock en el Parque' AS evento, 'General' AS zona, 'De pie, frente al escenario' AS descripcion, 80.00 AS precio, 300 AS stock
  UNION ALL SELECT 'Festival Rock en el Parque', 'VIP', 'Zona elevada con barra propia', 180.00, 60
  UNION ALL SELECT 'Clásico de fútbol: final de temporada', 'Oriente', 'Tribuna Oriente', 45.00, 8
  UNION ALL SELECT 'Clásico de fútbol: final de temporada', 'Occidente', 'Tribuna Occidente, techada', 70.00, 10
  UNION ALL SELECT 'Noche de stand-up', 'General', NULL, 35.00, 150
  UNION ALL SELECT 'Noche de stand-up', 'Primera fila', 'Las tres primeras filas', 60.00, 40
  UNION ALL SELECT 'Cine bajo las estrellas', 'Entrada libre', 'Hasta agotar el aforo', 0.00, 250
  UNION ALL SELECT 'Concierto sinfónico de gala', 'Galería', NULL, 25.00, 200
  UNION ALL SELECT 'Concierto sinfónico de gala', 'Platea', 'Butacas numeradas', 60.00, 150
  UNION ALL SELECT 'Corrida 10K de fin de año', 'Inscripción', 'Incluye polo y medalla', 60.00, 500
) AS z
INNER JOIN eventos e ON e.nombre = z.evento;
