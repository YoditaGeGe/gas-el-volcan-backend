package com.elvolcan.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Token para el resto de la API")
public record LoginResponse(
        @Schema(description = "JWT. Se pega en Authorize.") String token,
        @Schema(example = "Bearer") String tokenType,
        @Schema(description = "Cuanto dura el JWT, en milisegundos") long expiresInMs,
        @Schema(description = "Sirve solo para pedir un JWT nuevo. No se usa en Authorize.") String refreshToken) {
}
