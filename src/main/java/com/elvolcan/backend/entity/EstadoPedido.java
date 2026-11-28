package com.elvolcan.backend.entity;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Por donde va el pedido")
public enum EstadoPedido {
    PENDIENTE,
    ASIGNADO,
    EN_CAMINO,
    ENTREGADO,
    CANCELADO
}
