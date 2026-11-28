package com.elvolcan.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Token de renovacion, distinto del JWT de acceso")
public record RefreshRequest(
        @Schema(description = "El refreshToken que devolvio el login") String refreshToken) {
}
