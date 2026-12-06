package com.proyecto.formsbackend.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Respuesta uniforme de error")
public record ErrorResponse(
        @Schema(description = "Fecha y hora del error", example = "2026-12-06T10:15:30")
        LocalDateTime fechaHora,
        @Schema(description = "Código HTTP", example = "404")
        int estado,
        @Schema(description = "Nombre del estado HTTP", example = "Not Found")
        String error,
        @Schema(description = "Detalle del error", example = "No existe un requerimiento con el ID 99.")
        String mensaje
) {
}
