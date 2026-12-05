-- =====================================================================
-- DATOS DE DEMOSTRACION: categorias, 6 eventos publicados y sus zonas
-- =====================================================================
-- Los eventos viven en la base de datos de cada uno, no en git: ejecuta este script
-- despues de Boleteria_Script.sql para tener la cartelera con eventos.
--
-- Se puede ejecutar mas de una vez: no duplica nada (INSERT IGNORE y NOT EXISTS).
-- Las fechas se calculan desde hoy, asi los eventos siempre salen como "proximos".
-- Las imagenes usan los banners que ya trae el proyecto; se cambian en Administracion.

USE boleteria;

-- 1. CATEGORIAS (nombre es UNIQUE: INSERT IGNORE no repite las que ya existen)
INSERT IGNORE INTO categorias (nombre, descripcion, estado) VALUES
  ('Concierto', 'Música en vivo: festivales, bandas y orquestas', TRUE),
  ('Deporte',   'Partidos, carreras y competencias',            TRUE),
  ('Comedia',   'Stand-up e improvisación',                     TRUE),
  ('Cine',      'Funciones especiales y al aire libre',         TRUE);

-- 2. EVENTOS (los crea el usuario "coordinador", que es TRABAJADOR en los datos de prueba)
INSERT INTO eventos (id_categoria, id_usuario, nombre, descripcion, lugar, direccion, fecha_evento, imagen, estado)
SELECT c.id_categoria, u.id_usuario, d.nombre, d.descripcion, d.lugar, d.direccion,
       DATE_ADD(CURDATE(), INTERVAL d.dias DAY) + INTERVAL d.hora HOUR_MINUTE,
       d.imagen, 'PUBLICADO'
FROM (
  SELECT 'Festival Rock en el Parque' AS nombre, 'Concierto' AS categoria,
         'Seis bandas nacionales en una sola noche, con zona de comida y food trucks.' AS descripcion,
         'Parque de la Exposición' AS lugar, 'Av. 28 de Julio, Cercado de Lima' AS direccion,
         7 AS dias, '20:00' AS hora, 'img/banner/banner03.png' AS imagen
  UNION ALL SELECT 'Clásico de fútbol: final de temporada', 'Deporte',
         'El partido que define al campeón del año. Puertas abiertas dos horas antes.',
         'Estadio Nacional', 'Calle José Díaz s/n, Lima', 9, '15:30', NULL
  UNION ALL SELECT 'Noche de stand-up', 'Comedia',
         'Cuatro comediantes, una hora y media de humor para mayores de 16 años.',
         'Centro de Convenciones', 'Av. José Larco 1150, Miraflores', 13, '21:00', 'img/banner/banner04.png'
  UNION ALL SELECT 'Cine bajo las estrellas', 'Cine',
         'Función al aire libre de un clásico familiar. Trae tu manta; hay sillas limitadas.',
         'Parque Kennedy', 'Av. Diagonal, Miraflores', 15, '19:00', 'img/banner/banner02.png'
  UNION ALL SELECT 'Concierto sinfónico de gala', 'Concierto',
         'La orquesta y el coro interpretan obras clásicas y populares.',
         'Gran Teatro Nacional', 'Av. Javier Prado Este 2225, San Borja', 17, '19:30', 'img/banner/banner01.png'
  UNION ALL SELECT 'Corrida 10K de fin de año', 'Deporte',
         'Recorrido junto al mar con hidratación cada 2.5 km y medalla para quienes terminen.',
         'Circuito de playas, Costa Verde', 'Bajada Balta, Miraflores', 23, '06:30', NULL
) AS d
INNER JOIN categorias c ON c.nombre = d.categoria
INNER JOIN usuarios u ON u.usuario = 'coordinador'
WHERE NOT EXISTS (SELECT 1 FROM eventos e WHERE e.nombre = d.nombre);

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
