package com.proyecto.formsbackend.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Activar o desactivar un usuario")
public record CambioActivoRequest(
        @Schema(example = "false", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Indique si el usuario queda activo.")
        Boolean activo
) {
}
