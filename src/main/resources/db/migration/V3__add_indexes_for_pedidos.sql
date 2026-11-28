CREATE INDEX idx_pedidos_estado ON pedidos (estado);
CREATE INDEX idx_pedidos_fecha_pedido ON pedidos (fecha_pedido);
CREATE INDEX idx_pedidos_cliente_producto ON pedidos (cliente_id, producto_id);
