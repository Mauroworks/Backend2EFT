-- Script de datos de prueba para Minimarket

-- Crear roles
INSERT INTO rol (nombre) VALUES ('ADMIN');
INSERT INTO rol (nombre) VALUES ('USER');
INSERT INTO rol (nombre) VALUES ('VENDEDOR');

-- Crear usuarios (contraseña: password - BCrypt encoded)
-- Nota: Las contraseñas se hashean con BCrypt en la aplicación
INSERT INTO usuario (username, password) VALUES ('admin', '$2a$10$R9h7cIPz0OZFFuB5zNMKI.KHST3/Oy0jWMEJlYana5zDQSqJpaASi');
INSERT INTO usuario (username, password) VALUES ('user1', '$2a$10$R9h7cIPz0OZFFuB5zNMKI.KHST3/Oy0jWMEJlYana5zDQSqJpaASi');

-- Asignar roles a usuarios
INSERT INTO usuario_roles (usuario_id, rol_id) VALUES (1, 1); -- admin = ADMIN
INSERT INTO usuario_roles (usuario_id, rol_id) VALUES (2, 2); -- user1 = USER

-- Crear categorías
INSERT INTO categoria (nombre) VALUES ('Lacteos');
INSERT INTO categoria (nombre) VALUES ('Bebidas');
INSERT INTO categoria (nombre) VALUES ('Alimentos');

-- Crear productos
INSERT INTO producto (nombre, precio, stock, categoria_id) VALUES ('Leche', 2500.0, 100, 1);
INSERT INTO producto (nombre, precio, stock, categoria_id) VALUES ('Queso', 3500.0, 50, 1);
INSERT INTO producto (nombre, precio, stock, categoria_id) VALUES ('Yogurt', 2000.0, 75, 1);
INSERT INTO producto (nombre, precio, stock, categoria_id) VALUES ('Jugo Natural', 1500.0, 200, 2);
INSERT INTO producto (nombre, precio, stock, categoria_id) VALUES ('Café', 4000.0, 120, 2);
INSERT INTO producto (nombre, precio, stock, categoria_id) VALUES ('Pan', 1200.0, 300, 3);
INSERT INTO producto (nombre, precio, stock, categoria_id) VALUES ('Arroz', 5000.0, 100, 3);

-- Crear movimientos de inventario
INSERT INTO inventario (cantidad, fecha_movimiento, tipo_movimiento, producto_id) 
VALUES (50, CURRENT_TIMESTAMP(), 'Entrada', 1);
INSERT INTO inventario (cantidad, fecha_movimiento, tipo_movimiento, producto_id) 
VALUES (30, CURRENT_TIMESTAMP(), 'Entrada', 2);

-- Crear ventas
INSERT INTO venta (fecha, usuario_id) VALUES (CURRENT_TIMESTAMP(), 1);
INSERT INTO venta (fecha, usuario_id) VALUES (CURRENT_TIMESTAMP(), 1);

-- Crear detalles de venta
INSERT INTO detalle_venta (cantidad, precio, producto_id, venta_id) VALUES (2, 2500.0, 1, 1);
INSERT INTO detalle_venta (cantidad, precio, producto_id, venta_id) VALUES (3, 1500.0, 4, 1);
INSERT INTO detalle_venta (cantidad, precio, producto_id, venta_id) VALUES (1, 4000.0, 5, 2);
INSERT INTO detalle_venta (cantidad, precio, producto_id, venta_id) VALUES (5, 1200.0, 6, 2);

-- Crear items de carrito
INSERT INTO carrito (cantidad, producto_id, usuario_id) VALUES (1, 1, 2);
INSERT INTO carrito (cantidad, producto_id, usuario_id) VALUES (2, 4, 2);
INSERT INTO carrito (cantidad, producto_id, usuario_id) VALUES (1, 5, 2);
