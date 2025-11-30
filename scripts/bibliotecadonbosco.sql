-- =============================================
-- SISTEMA DE BIBLIOTECA - COLEGIO DON BOSCO
-- Base de datos: MySQL/MariaDB
-- =============================================

-- Crear la base de datos
CREATE DATABASE IF NOT EXISTS bibliotecadonbosco;
USE bibliotecadonbosco;

-- =============================================
-- TABLA: usuarios
-- =============================================
CREATE TABLE usuarios (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    correo VARCHAR(100) UNIQUE NOT NULL,
    contrasena VARCHAR(100) NOT NULL,
    tipo_usuario ENUM('ADMIN', 'PROFESOR', 'ALUMNO') NOT NULL,
    estado_cuenta ENUM('ACTIVO', 'BLOQUEADO', 'INACTIVO') DEFAULT 'ACTIVO',
    fecha_registro DATE NOT NULL,
    fecha_ultimo_acceso DATE,
    telefono VARCHAR(20),
    direccion TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Índices para optimizar búsquedas
    INDEX idx_correo (correo),
    INDEX idx_tipo_usuario (tipo_usuario),
    INDEX idx_estado_cuenta (estado_cuenta),
    INDEX idx_fecha_registro (fecha_registro)
);

-- =============================================
-- TABLA: documentos
-- =============================================
CREATE TABLE documentos (
    id_documento VARCHAR(20) PRIMARY KEY,
    titulo VARCHAR(255) NOT NULL,
    autor VARCHAR(100) NOT NULL,
    autores_secundarios TEXT,
    año_publicacion INT,
    editorial VARCHAR(100),
    isbn VARCHAR(20),
    tipo_documento ENUM('LIBRO', 'REVISTA', 'TESIS', 'CD', 'OBRA', 'PERIODICO') NOT NULL,
    descripcion TEXT,
    clasificacion VARCHAR(50),
    temas TEXT,
    idioma VARCHAR(30) DEFAULT 'Español',
    numero_paginas INT,
    edicion VARCHAR(50),
    ubicacion_fisica VARCHAR(100),
    cantidad_ejemplares INT DEFAULT 0,
    ejemplares_disponibles INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Índices para optimizar búsquedas
    INDEX idx_titulo (titulo),
    INDEX idx_autor (autor),
    INDEX idx_tipo_documento (tipo_documento),
    INDEX idx_isbn (isbn),
    INDEX idx_clasificacion (clasificacion),
    INDEX idx_año_publicacion (año_publicacion),
    INDEX idx_ubicacion_fisica (ubicacion_fisica)
);

-- =============================================
-- TABLA: ejemplares
-- =============================================
CREATE TABLE ejemplares (
    id_ejemplar VARCHAR(20) PRIMARY KEY,
    id_documento VARCHAR(20) NOT NULL,
    codigo_ejemplar VARCHAR(50) UNIQUE NOT NULL,
    estado ENUM('DISPONIBLE', 'PRESTADO', 'DANADO', 'PERDIDO', 'EN_REPARACION') DEFAULT 'DISPONIBLE',
    ubicacion_especifica VARCHAR(100),
    notas TEXT,
    fecha_adquisicion DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Clave foránea y índices
    FOREIGN KEY (id_documento) REFERENCES documentos(id_documento) ON DELETE CASCADE,
    INDEX idx_documento (id_documento),
    INDEX idx_codigo_ejemplar (codigo_ejemplar),
    INDEX idx_estado (estado),
    INDEX idx_ubicacion_especifica (ubicacion_especifica)
);

-- =============================================
-- TABLA: prestamos
-- =============================================
CREATE TABLE prestamos (
    id_prestamo INT AUTO_INCREMENT PRIMARY KEY,
    id_ejemplar VARCHAR(20) NOT NULL,
    id_usuario INT NOT NULL,
    fecha_prestamo DATE NOT NULL,
    fecha_devolucion_prevista DATE NOT NULL,
    fecha_devolucion_real DATE,
    estado ENUM('ACTIVO', 'DEVUELTO', 'VENCIDO', 'CON_MORA') DEFAULT 'ACTIVO',
    mora_acumulada DECIMAL(10,2) DEFAULT 0.00,
    observaciones TEXT,
    fecha_renovacion DATE,
    numero_renovaciones INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Claves foráneas y índices
    FOREIGN KEY (id_ejemplar) REFERENCES ejemplares(id_ejemplar) ON DELETE CASCADE,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE,
    INDEX idx_usuario (id_usuario),
    INDEX idx_ejemplar (id_ejemplar),
    INDEX idx_estado (estado),
    INDEX idx_fecha_prestamo (fecha_prestamo),
    INDEX idx_fecha_devolucion_prevista (fecha_devolucion_prevista),
    INDEX idx_fecha_devolucion_real (fecha_devolucion_real)
);

-- =============================================
-- TABLA: configuraciones
-- =============================================
CREATE TABLE configuraciones (
    clave VARCHAR(50) PRIMARY KEY,
    valor TEXT NOT NULL,
    descripcion TEXT,
    tipo ENUM('NUMERO', 'TEXTO', 'BOOLEANO', 'FECHA') NOT NULL,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_tipo (tipo)
);

-- =============================================
-- DATOS INICIALES
-- =============================================

-- Usuario administrador por defecto
INSERT INTO usuarios (
    nombre_completo, 
    correo, 
    contrasena, 
    tipo_usuario, 
    estado_cuenta, 
    fecha_registro,
    telefono,
    direccion
) VALUES (
    'Administrador Principal',
    'admin@bibliotecadonbosco.edu',
    'admin123',
    'ADMIN',
    'ACTIVO',
    CURDATE(),
    '+503 2234-5678',
    'Colegio Don Bosco, San Salvador'
);

-- Configuraciones del sistema
INSERT INTO configuraciones (clave, valor, descripcion, tipo) VALUES
('MORA_DIARIA', '1.50', 'Mora diaria por retraso en dólares', 'NUMERO'),
('DIAS_GRACIA', '2', 'Días de gracia antes de aplicar mora', 'NUMERO'),
('MORA_MAXIMA', '50.00', 'Mora máxima acumulable por préstamo', 'NUMERO'),
('BLOQUEAR_AUTOMATICAMENTE', 'true', 'Bloquear usuarios automáticamente por mora', 'BOOLEANO'),
('NOTIFICAR_MORA', 'true', 'Notificar cuando se genere mora', 'BOOLEANO'),
('LIMITE_PRESTAMOS_PROFESOR', '6', 'Límite de préstamos simultáneos para profesores', 'NUMERO'),
('LIMITE_PRESTAMOS_ALUMNO', '3', 'Límite de préstamos simultáneos para alumnos', 'NUMERO'),
('DIAS_PRESTAMO_PROFESOR', '15', 'Días de préstamo para profesores', 'NUMERO'),
('DIAS_PRESTAMO_ALUMNO', '7', 'Días de préstamo para alumnos', 'NUMERO'),
('MAX_RENOVACIONES_PROFESOR', '2', 'Máximo de renovaciones para profesores', 'NUMERO'),
('MAX_RENOVACIONES_ALUMNO', '1', 'Máximo de renovaciones para alumnos', 'NUMERO'),
('NOMBRE_BIBLIOTECA', 'Biblioteca Colegio Don Bosco', 'Nombre de la biblioteca', 'TEXTO'),
('DIAS_SUSPENSION_MORA', '30', 'Días de suspensión por mora', 'NUMERO');

-- Documentos de ejemplo
INSERT INTO documentos (
    id_documento, 
    titulo, 
    autor, 
    tipo_documento, 
    isbn, 
    año_publicacion, 
    editorial, 
    clasificacion,
    descripcion,
    temas,
    idioma,
    numero_paginas,
    edicion,
    ubicacion_fisica,
    cantidad_ejemplares,
    ejemplares_disponibles
) VALUES 
('DOC001', 'Cien años de soledad', 'Gabriel García Márquez', 'LIBRO', '978-8439728362', 1967, 'Editorial Sudamericana', '863.64 G216c', 'Novela del realismo mágico que narra la historia de la familia Buendía en Macondo', 'Realismo mágico, Literatura latinoamericana, Familia', 'Español', 471, '1a edición', 'Estante A-1', 2, 2),
('DOC002', 'El principito', 'Antoine de Saint-Exupéry', 'LIBRO', '978-0156013987', 1943, 'Reynal & Hitchcock', '843.912 S145p', 'Fábula poética sobre un pequeño príncipe que viaja por el universo', 'Fábula, Filosofía, Aventura', 'Español', 96, 'Edición ilustrada', 'Estante A-2', 1, 1),
('DOC003', 'Java: How to Program', 'Paul Deitel', 'LIBRO', '978-0134743356', 2017, 'Pearson', '005.133 D325', 'Comprehensive guide to Java programming', 'Programación, Java, Informática', 'Español', 1248, '11a edición', 'Estante B-1', 3, 3),
('DOC004', 'National Geographic', 'Varios Autores', 'REVISTA', 'ISSN-0036-8733', 2024, 'National Geographic Society', '050 N277', 'Revista mensual de geografía, ciencia, historia y cultura', 'Ciencia, Naturaleza, Cultura, Fotografía', 'Español', NULL, 'Enero 2024', 'Hemeroteca', 1, 1),
('DOC005', 'Tesís: Inteligencia Artificial', 'María Rodríguez', 'TESIS', NULL, 2023, 'Universidad Don Bosco', '006.3 R696', 'Investigación sobre aplicaciones de IA en educación', 'Inteligencia Artificial, Educación, Tecnología', 'Español', 120, 'Original', 'Sección Tesis', 1, 1);

-- Ejemplares de ejemplo
INSERT INTO ejemplares (
    id_ejemplar,
    id_documento,
    codigo_ejemplar,
    estado,
    ubicacion_especifica,
    fecha_adquisicion
) VALUES 
('EJ001', 'DOC001', 'LIB-001', 'DISPONIBLE', 'Estante A-1, Sección Literatura', '2023-01-15'),
('EJ002', 'DOC001', 'LIB-002', 'DISPONIBLE', 'Estante A-1, Sección Literatura', '2023-01-15'),
('EJ003', 'DOC002', 'LIB-003', 'DISPONIBLE', 'Estante A-2, Sección Infantil', '2023-02-20'),
('EJ004', 'DOC003', 'LIB-JAVA-001', 'DISPONIBLE', 'Estante B-1, Sección Informática', '2023-03-10'),
('EJ005', 'DOC003', 'LIB-JAVA-002', 'DISPONIBLE', 'Estante B-1, Sección Informática', '2023-03-10'),
('EJ006', 'DOC003', 'LIB-JAVA-003', 'DISPONIBLE', 'Estante B-1, Sección Informática', '2023-03-10'),
('EJ007', 'DOC004', 'REV-001', 'DISPONIBLE', 'Hemeroteca, Sección Revistas 2024', '2024-01-05'),
('EJ008', 'DOC005', 'TES-001', 'DISPONIBLE', 'Sección Tesis, Estante T-1', '2023-12-01');

-- Usuarios de ejemplo (profesores y alumnos)
INSERT INTO usuarios (
    nombre_completo, 
    correo, 
    contrasena, 
    tipo_usuario, 
    estado_cuenta, 
    fecha_registro,
    telefono,
    direccion
) VALUES 
('Dr. Carlos Méndez', 'carlos.mendez@donbosco.edu', 'prof123', 'PROFESOR', 'ACTIVO', '2024-01-10', '+503 2234-5679', 'San Salvador'),
('Lic. Ana García', 'ana.garcia@donbosco.edu', 'prof456', 'PROFESOR', 'ACTIVO', '2024-01-10', '+503 2234-5680', 'Santa Tecla'),
('Juan Pérez López', 'juan.perez@est.donbosco.edu', 'alum123', 'ALUMNO', 'ACTIVO', '2024-01-15', '+503 2234-5681', 'San Salvador'),
('María Hernández', 'maria.hernandez@est.donbosco.edu', 'alum456', 'ALUMNO', 'ACTIVO', '2024-01-15', '+503 2234-5682', 'Soyapango'),
('Pedro Martínez', 'pedro.martinez@est.donbosco.edu', 'alum789', 'ALUMNO', 'ACTIVO', '2024-01-15', '+503 2234-5683', 'Mejicanos');

-- =============================================
-- VISTAS ÚTILES
-- =============================================

-- Vista para préstamos activos con información completa
CREATE VIEW vista_prestamos_activos AS
SELECT 
    p.id_prestamo,
    p.fecha_prestamo,
    p.fecha_devolucion_prevista,
    p.estado,
    u.nombre_completo AS usuario,
    u.tipo_usuario,
    d.titulo AS documento,
    e.codigo_ejemplar,
    d.autor
FROM prestamos p
JOIN usuarios u ON p.id_usuario = u.id_usuario
JOIN ejemplares e ON p.id_ejemplar = e.id_ejemplar
JOIN documentos d ON e.id_documento = d.id_documento
WHERE p.estado = 'ACTIVO';

-- Vista para documentos con disponibilidad
CREATE VIEW vista_documentos_disponibilidad AS
SELECT 
    d.id_documento,
    d.titulo,
    d.autor,
    d.tipo_documento,
    d.clasificacion,
    d.ubicacion_fisica,
    d.cantidad_ejemplares,
    d.ejemplares_disponibles,
    CASE 
        WHEN d.ejemplares_disponibles > 0 THEN 'DISPONIBLE'
        ELSE 'NO DISPONIBLE'
    END AS estado_disponibilidad
FROM documentos d;

-- Vista para usuarios con mora
CREATE VIEW vista_usuarios_con_mora AS
SELECT 
    u.id_usuario,
    u.nombre_completo,
    u.correo,
    u.tipo_usuario,
    COUNT(p.id_prestamo) AS prestamos_con_mora,
    SUM(p.mora_acumulada) AS total_mora
FROM usuarios u
JOIN prestamos p ON u.id_usuario = p.id_usuario
WHERE p.mora_acumulada > 0 AND p.estado != 'DEVUELTO'
GROUP BY u.id_usuario, u.nombre_completo, u.correo, u.tipo_usuario;

-- =============================================
-- PROCEDIMIENTOS ALMACENADOS
-- =============================================

-- Procedimiento para calcular moras automáticamente
DELIMITER //
CREATE PROCEDURE calcular_moras_automaticas()
BEGIN
    UPDATE prestamos 
    SET mora_acumulada = 
        GREATEST(
            0,
            DATEDIFF(CURDATE(), fecha_devolucion_prevista) - 
            (SELECT valor FROM configuraciones WHERE clave = 'DIAS_GRACIA')
        ) * 
        (SELECT valor FROM configuraciones WHERE clave = 'MORA_DIARIA'),
        estado = 'CON_MORA'
    WHERE estado = 'ACTIVO' 
    AND fecha_devolucion_prevista < CURDATE()
    AND DATEDIFF(CURDATE(), fecha_devolucion_prevista) > 
        (SELECT valor FROM configuraciones WHERE clave = 'DIAS_GRACIA');
END //
DELIMITER ;

-- Procedimiento para renovar préstamo
DELIMITER //
CREATE PROCEDURE renovar_prestamo(
    IN p_id_prestamo INT,
    IN p_id_usuario INT
)
BEGIN
    DECLARE v_tipo_usuario VARCHAR(20);
    DECLARE v_max_renovaciones INT;
    DECLARE v_actual_renovaciones INT;
    DECLARE v_dias_prestamo INT;
    
    -- Obtener tipo de usuario
    SELECT tipo_usuario INTO v_tipo_usuario
    FROM usuarios WHERE id_usuario = p_id_usuario;
    
    -- Obtener configuraciones según tipo de usuario
    IF v_tipo_usuario = 'PROFESOR' THEN
        SELECT valor INTO v_max_renovaciones FROM configuraciones WHERE clave = 'MAX_RENOVACIONES_PROFESOR';
        SELECT valor INTO v_dias_prestamo FROM configuraciones WHERE clave = 'DIAS_PRESTAMO_PROFESOR';
    ELSE
        SELECT valor INTO v_max_renovaciones FROM configuraciones WHERE clave = 'MAX_RENOVACIONES_ALUMNO';
        SELECT valor INTO v_dias_prestamo FROM configuraciones WHERE clave = 'DIAS_PRESTAMO_ALUMNO';
    END IF;
    
    -- Obtener renovaciones actuales
    SELECT numero_renovaciones INTO v_actual_renovaciones
    FROM prestamos WHERE id_prestamo = p_id_prestamo;
    
    -- Verificar si puede renovar
    IF v_actual_renovaciones < v_max_renovaciones THEN
        UPDATE prestamos 
        SET fecha_devolucion_prevista = DATE_ADD(fecha_devolucion_prevista, INTERVAL v_dias_prestamo DAY),
            numero_renovaciones = numero_renovaciones + 1,
            fecha_renovacion = CURDATE()
        WHERE id_prestamo = p_id_prestamo;
        
        SELECT 'RENOVACION_EXITOSA' AS resultado;
    ELSE
        SELECT 'MAXIMO_RENOVACIONES_ALCANZADO' AS resultado;
    END IF;
END //
DELIMITER ;

-- =============================================
-- TRIGGERS
-- =============================================

-- Trigger para actualizar contadores de ejemplares automáticamente
DELIMITER //
CREATE TRIGGER after_insert_ejemplar
AFTER INSERT ON ejemplares
FOR EACH ROW
BEGIN
    UPDATE documentos 
    SET cantidad_ejemplares = cantidad_ejemplares + 1,
        ejemplares_disponibles = ejemplares_disponibles + 1
    WHERE id_documento = NEW.id_documento;
END //
DELIMITER ;

-- Trigger para actualizar contadores al eliminar ejemplar
DELIMITER //
CREATE TRIGGER after_delete_ejemplar
AFTER DELETE ON ejemplares
FOR EACH ROW
BEGIN
    UPDATE documentos 
    SET cantidad_ejemplares = cantidad_ejemplares - 1,
        ejemplares_disponibles = ejemplares_disponibles - 
        CASE WHEN OLD.estado = 'DISPONIBLE' THEN 1 ELSE 0 END
    WHERE id_documento = OLD.id_documento;
END //
DELIMITER ;

-- Trigger para actualizar disponibilidad al cambiar estado de ejemplar
DELIMITER //
CREATE TRIGGER after_update_ejemplar
AFTER UPDATE ON ejemplares
FOR EACH ROW
BEGIN
    IF OLD.estado != NEW.estado THEN
        IF OLD.estado = 'DISPONIBLE' AND NEW.estado != 'DISPONIBLE' THEN
            UPDATE documentos 
            SET ejemplares_disponibles = ejemplares_disponibles - 1
            WHERE id_documento = NEW.id_documento;
        ELSEIF OLD.estado != 'DISPONIBLE' AND NEW.estado = 'DISPONIBLE' THEN
            UPDATE documentos 
            SET ejemplares_disponibles = ejemplares_disponibles + 1
            WHERE id_documento = NEW.id_documento;
        END IF;
    END IF;
END //
DELIMITER ;

-- =============================================
-- MENSAJE FINAL
-- =============================================

SELECT '==================================' AS '';
SELECT 'BASE DE DATOS CREADA EXITOSAMENTE' AS '';
SELECT '==================================' AS '';
SELECT '' AS '';
SELECT '📊 RESUMEN DE DATOS INICIALES:' AS '';
SELECT '' AS '';
SELECT CONCAT('👤 Usuarios: ', COUNT(*)) FROM usuarios;
SELECT CONCAT('📚 Documentos: ', COUNT(*)) FROM documentos;
SELECT CONCAT('📦 Ejemplares: ', COUNT(*)) FROM ejemplares;
SELECT CONCAT('⚙️ Configuraciones: ', COUNT(*)) FROM configuraciones;
SELECT '' AS '';
SELECT '🔑 Credenciales de acceso:' AS '';
SELECT '   Usuario: admin@bibliotecadonbosco.edu' AS '';
SELECT '   Contraseña: admin123' AS '';
SELECT '' AS '';
SELECT '🚀 ¡Sistema listo para usar!' AS '';