-- ============================================
-- DATOS DE PRUEBA PARA LA APLICACIÓN CINE
-- ============================================

-- ============================================
-- USUARIOS
-- ============================================
INSERT INTO usuarios (nombre, apellido, fecha_nacimiento, correo, telefono, contraseña) VALUES
('Juan', 'Pérez', '1990-05-15', 'juan.perez@example.com', '123456789', 'password123'),
('María', 'González', '1995-03-20', 'maria.gonzalez@example.com', '555123456', 'mypassword123'),
('Carlos', 'Rodríguez', '1988-11-10', 'carlos.rodriguez@example.com', '666789012', 'securepass456'),
('Ana', 'Martínez', '1992-07-25', 'ana.martinez@example.com', '777888999', 'anapass789'),
('Luis', 'Sánchez', '1985-12-05', 'luis.sanchez@example.com', '888999000', 'luispass123');

-- ============================================
-- PELÍCULAS
-- ============================================
INSERT INTO peliculas (titulo, genero, duracion, sinopsis, actores_principales, actores_secundarios, director) VALUES
('El Padrino', 'Drama', 175, 'La historia de una familia de la mafia italiana en Nueva York', 'Marlon Brando, Al Pacino', 'James Caan, Robert Duvall', 'Francis Ford Coppola'),
('Inception', 'Ciencia Ficción', 148, 'Un ladrón que roba secretos a través de la tecnología de compartir sueños', 'Leonardo DiCaprio, Marion Cotillard', 'Tom Hardy, Ellen Page', 'Christopher Nolan'),
('Matrix', 'Ciencia Ficción', 136, 'Un programador descubre que la realidad es una simulación', 'Keanu Reeves, Laurence Fishburne', 'Carrie-Anne Moss, Hugo Weaving', 'Lana Wachowski, Lilly Wachowski'),
('Pulp Fiction', 'Crimen', 154, 'Historias entrelazadas de crimen en Los Ángeles', 'John Travolta, Samuel L. Jackson', 'Uma Thurman, Bruce Willis', 'Quentin Tarantino'),
('El Señor de los Anillos: La Comunidad del Anillo', 'Fantasía', 178, 'Un hobbit emprende un viaje épico para destruir un anillo mágico', 'Elijah Wood, Ian McKellen', 'Orlando Bloom, Viggo Mortensen', 'Peter Jackson');

-- ============================================
-- SESIONES
-- ============================================
INSERT INTO sesiones (fecha, hora, pelicula_id) VALUES
('2024-12-20', '20:00:00', 1),
('2024-12-20', '22:30:00', 1),
('2024-12-21', '19:00:00', 2),
('2024-12-21', '21:30:00', 2),
('2024-12-22', '18:00:00', 3),
('2024-12-22', '20:30:00', 3),
('2024-12-23', '19:30:00', 4),
('2024-12-23', '22:00:00', 4),
('2024-12-24', '17:00:00', 5),
('2024-12-24', '20:00:00', 5);

-- ============================================
-- RELACIÓN MANY-TO-MANY: USUARIOS - SESIONES
-- ============================================
INSERT INTO sesiones_usuarios (sesion_id, usuario_id) VALUES
(1, 1),
(1, 2),
(2, 1),
(3, 2),
(3, 3),
(4, 1),
(4, 2),
(4, 3),
(5, 4),
(6, 5);

-- ============================================
-- COMPRAS
-- ============================================
INSERT INTO compras (usuario_id) VALUES
(1),
(1),
(2),
(2),
(3),
(4),
(5);

-- ============================================
-- ENTRADAS
-- ============================================
INSERT INTO entradas (fecha, precio, metodo_pago, compra_id) VALUES
('2024-12-20', 12.50, 'TARJETA', 1),
('2024-12-20', 12.50, 'EFECTIVO', 1),
('2024-12-21', 15.00, 'TARJETA', 2),
('2024-12-21', 15.00, 'TARJETA', 2),
('2024-12-22', 10.00, 'TRANSFERENCIA', 3),
('2024-12-23', 18.75, 'TARJETA', 4),
('2024-12-24', 14.00, 'EFECTIVO', 5),
('2024-12-24', 14.00, 'TARJETA', 5),
('2024-12-25', 16.50, 'TARJETA', 6),
('2024-12-25', 16.50, 'EFECTIVO', 7);

-- ============================================
-- FACTURAS (generadas automáticamente para cada entrada)
-- ============================================
INSERT INTO facturas (fecha, total, entrada_id) VALUES
('2024-12-20', 12.50, 1),
('2024-12-20', 12.50, 2),
('2024-12-21', 15.00, 3),
('2024-12-21', 15.00, 4),
('2024-12-22', 10.00, 5),
('2024-12-23', 18.75, 6),
('2024-12-24', 14.00, 7),
('2024-12-24', 14.00, 8),
('2024-12-25', 16.50, 9),
('2024-12-25', 16.50, 10);
