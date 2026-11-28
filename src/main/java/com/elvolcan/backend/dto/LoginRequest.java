package com.elvolcan.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos para entrar")
public record LoginRequest(
        @Schema(example = "admin") String username,
        @Schema(example = "admin123") String password) {
}
