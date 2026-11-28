INSERT INTO clientes (nombre, direccion, telefono, email, clave) VALUES
('Ana Pérez', 'Av. Libertad 1234, Chillán', '+56911111111', 'ana.perez@email.com', 'cliente123'),
('Bruno Soto', 'Calle Constitución 456, Chillán', '+56922222222', 'bruno.soto@email.com', 'cliente123'),
('Carla Díaz', 'Pasaje Los Aromos 78, Chillán Viejo', '+56933333333', 'carla.diaz@email.com', 'cliente123'),
('Diego Ruiz', 'Camino a Pinto Km 3, Pinto', '+56944444444', 'diego.ruiz@email.com', 'cliente123'),
('Elena Mora', 'Av. Collín 890, Chillán', '+56955555555', 'elena.mora@email.com', 'cliente123');

INSERT INTO productos (nombre, tipo_kg, descripcion, precio, stock, imagen, tipo_uso) VALUES
('Cilindro 5 kg', 5, 'Cilindro de gas licuado 5 kg para uso residencial', 8990.00, 80, '/img/gas5kg.png', 'Departamento'),
('Cilindro 11 kg', 11, 'Cilindro de gas licuado 11 kg uso residencial', 14990.00, 120, '/img/gas11kg.png', 'Casa'),
('Cilindro 15 kg', 15, 'Cilindro de gas licuado 15 kg residencial/comercial', 18990.00, 90, '/img/gas15kg.png', 'Negocio'),
('Cilindro 11 kg comercial', 11, 'Cilindro 11 kg para locales comerciales', 15490.00, 40, '/img/gas11kg.png', 'Casa'),
('Cilindro 15 kg comercial', 15, 'Cilindro 15 kg alto consumo comercial', 19490.00, 35, '/img/gas15kg.png', 'Negocio');

INSERT INTO pedidos (cliente_id, producto_id, fecha_pedido, estado, total, metodo_pago, pago_registrado, repartidor) VALUES
(1, 2, '2026-11-11 08:15:00', 'ENTREGADO', 14990.00, 'EFECTIVO', TRUE, 'Repartidor 1'),
(2, 3, '2026-11-11 09:05:00', 'EN_CAMINO', 18990.00, 'EFECTIVO', FALSE, 'Repartidor 2'),
(3, 1, '2026-11-11 10:20:00', 'ASIGNADO', 8990.00, 'EFECTIVO', FALSE, 'Repartidor 1'),
(4, 2, '2026-11-11 11:40:00', 'PENDIENTE', 14990.00, 'EFECTIVO', FALSE, NULL),
(5, 5, '2026-11-11 12:10:00', 'PENDIENTE', 19490.00, 'TRANSFERENCIA', FALSE, NULL);
