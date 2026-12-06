package com.proyecto.formsbackend.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "Token de acceso y datos del usuario autenticado")
public record LoginResponse(
        @Schema(description = "JWT para enviar en el header Authorization: Bearer <token>")
        String token,
        @Schema(example = "Bearer") String tipo,
        @Schema(description = "Fecha y hora de expiración del token (UTC)") Instant expiraEn,
        UsuarioResponse usuario
) {
}
