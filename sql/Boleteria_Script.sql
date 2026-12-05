
CREATE DATABASE boleteria
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

#DROP Database boleteria;

USE boleteria;

-- 1. ROLES
CREATE TABLE roles (
    id_rol INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(30) NOT NULL UNIQUE,
    descripcion VARCHAR(100)
) ENGINE=InnoDB;

-- 2. USUARIOS
CREATE TABLE usuarios (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    usuario VARCHAR(30) NOT NULL UNIQUE,
    clave VARCHAR(255) NOT NULL,
    nombres VARCHAR(50) NOT NULL,
    apellidos VARCHAR(50) NOT NULL,
    correo VARCHAR(80) NOT NULL UNIQUE,
    telefono VARCHAR(15) NULL,
    cargo VARCHAR(50) NULL,
    id_rol INT NOT NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ultimo_acceso DATETIME NULL,

    CONSTRAINT fk_usuario_rol
        FOREIGN KEY (id_rol) REFERENCES roles(id_rol)
) ENGINE=InnoDB;

-- 3. CATEGORIAS
CREATE TABLE categorias (
    id_categoria INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL UNIQUE,
    descripcion VARCHAR(255),
    estado BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

-- 4. EVENTOS
CREATE TABLE eventos (
    id_evento INT AUTO_INCREMENT PRIMARY KEY,
    id_categoria INT NOT NULL,
    id_usuario INT NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT,
    lugar VARCHAR(150) NOT NULL,
    direccion VARCHAR(255),
    fecha_evento DATETIME NOT NULL,
    imagen VARCHAR(255),
    estado ENUM(
        'BORRADOR',
        'PUBLICADO',
        'FINALIZADO',
        'CANCELADO'
    ) NOT NULL DEFAULT 'BORRADOR',
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (id_categoria)
        REFERENCES categorias(id_categoria),

    FOREIGN KEY (id_usuario)
        REFERENCES usuarios(id_usuario),

    INDEX idx_evento_fecha (fecha_evento),
    INDEX idx_evento_estado (estado)
) ENGINE=InnoDB;

-- 5. TICKETS
CREATE TABLE tickets (
    id_ticket INT AUTO_INCREMENT PRIMARY KEY,
    id_evento INT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255),
    precio DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,

    FOREIGN KEY (id_evento)
        REFERENCES eventos(id_evento),

    CONSTRAINT chk_ticket_precio CHECK (precio >= 0),
    CONSTRAINT chk_ticket_stock CHECK (stock >= 0),

    UNIQUE KEY uk_evento_ticket (id_evento, nombre)
) ENGINE=InnoDB;

-- 6. ORDENES DE COMPRA
CREATE TABLE ordenes (
    id_orden INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    codigo VARCHAR(30) NOT NULL UNIQUE,
    fecha_orden DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total DECIMAL(10,2) NOT NULL,
    estado ENUM(
        'PENDIENTE',
        'PAGADA',
        'CANCELADA'
    ) NOT NULL DEFAULT 'PENDIENTE',

    FOREIGN KEY (id_usuario)
        REFERENCES usuarios(id_usuario),

    CONSTRAINT chk_orden_total CHECK (total >= 0),

    INDEX idx_orden_fecha (fecha_orden),
    INDEX idx_orden_estado (estado)
) ENGINE=InnoDB;

-- 7. DETALLE DE ORDEN
CREATE TABLE detalle_orden (
    id_detalle INT AUTO_INCREMENT PRIMARY KEY,
    id_orden INT NOT NULL,
    id_ticket INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,

    FOREIGN KEY (id_orden)
        REFERENCES ordenes(id_orden),

    FOREIGN KEY (id_ticket)
        REFERENCES tickets(id_ticket),

    CONSTRAINT chk_detalle_cantidad CHECK (cantidad > 0),
    CONSTRAINT chk_detalle_precio CHECK (precio_unitario >= 0),
    CONSTRAINT chk_detalle_subtotal CHECK (subtotal >= 0),

    UNIQUE KEY uk_orden_ticket (id_orden, id_ticket)
) ENGINE=InnoDB;

INSERT INTO categorias (nombre, descripcion, estado)
VALUES ('','',true);

INSERT INTO roles (id_Rol, nombre, descripcion) VALUES
  (1, 'ADMINISTRADOR', 'Acceso total al sistema'),
  (2, 'TRABAJADOR',   'Gestiona tickets y eventos'),
  (3, 'USUARIO',       'Consulta sus entradas compradas');

INSERT INTO usuarios (usuario, clave, nombres, apellidos, correo, id_rol, estado) VALUES
  ('admin',       SHA2('admin123', 256),    'Administrador', 'del Sistema', 'admin@cibertec.edu.pe',    1, 1),
  ('coordinador', SHA2('coord123', 256),    'Maria',         'Torres',      'mtorres@cibertec.edu.pe',  2, 1),
  ('jperez',      SHA2('coord123', 256),    'Jorge',         'Perez',       'jperez@cibertec.edu.pe',   2, 1),
  ('jlopez',      SHA2('docente123', 256),  'Juan',          'Lopez',       'jlopez@cibertec.edu.pe',   3, 1),
  ('dulloa',      SHA2('docente123', 256),  'Diana',         'Ulloa',       'dulloa@cibertec.edu.pe',   3, 1),
  ('rgomez',      SHA2('docente123', 256),  'Roberto',       'Gomez',       'rgomez@cibertec.edu.pe',   3, 1),
  ('cmendoza',    SHA2('docente123', 256),  'Carla',         'Mendoza',     'cmendoza@cibertec.edu.pe', 3, 1),
  ('psalazar',    SHA2('docente123', 256),  'Pedro',         'Salazar',     'psalazar@cibertec.edu.pe', 3, 1),
  ('inactivo',    SHA2('inactivo123', 256), 'Usuario',       'Bloqueado',   'inactivo@cibertec.edu.pe', 3, 0);

-- =====================================================================
-- PROCEDIMIENTOS: USUARIOS (LOGIN Y SESION)
-- =====================================================================
DELIMITER //
CREATE PROCEDURE sp_login(
  IN p_usuario VARCHAR(30),
  IN p_clave   VARCHAR(50)
)
BEGIN
  SELECT u.id_Usuario, u.usuario, u.nombres, u.apellidos, u.correo,
         u.id_Rol, r.nombre AS rol, u.ultimo_Acceso
  FROM usuarios u
  INNER JOIN roles r ON u.id_Rol = r.id_Rol
  WHERE u.usuario = p_usuario
    AND u.clave = SHA2(p_clave, 256)
    AND u.estado = 1;
END//
DELIMITER ;

#DROP PROCEDURE sp_obtener_usuario;

DELIMITER //
CREATE PROCEDURE sp_registrar_acceso(IN p_idUsuario INT)
BEGIN
  UPDATE usuarios SET ultimo_acceso = NOW() WHERE id_usuario = p_idUsuario;
END//

DELIMITER //
CREATE PROCEDURE sp_obtener_usuario(IN p_idUsuario INT)
BEGIN
  SELECT u.id_usuario, u.usuario, u.nombres, u.apellidos, u.correo,
         u.id_rol, r.nombre AS rol, u.ultimo_acceso
  FROM usuarios u
  INNER JOIN roles r ON u.id_rol = r.id_rol
  WHERE u.id_usuario = p_idUsuario;
END//

DELIMITER //
CREATE PROCEDURE sp_actualizar_datos_usuario(
  IN p_idUsuario INT,
  IN p_nombres   VARCHAR(50),
  IN p_apellidos VARCHAR(50),
  IN p_correo    VARCHAR(80)
)
BEGIN
  UPDATE usuarios
  SET nombres   = p_nombres,
      apellidos = p_apellidos,
      correo    = p_correo
  WHERE id_Usuario = p_idUsuario;
END //

#CALL sp_login('admin', 'admin123');
