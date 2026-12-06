package com.proyecto.formsbackend.api.dto;

import com.proyecto.formsbackend.modelo.EstadoRequerimiento;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Cambio de estado de un RQ (HU11)")
public record CambioEstadoRequest(
        @Schema(example = "VALIDACION", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "El estado es obligatorio.")
        EstadoRequerimiento estado,
        @Schema(example = "Listo para validación del analista.")
        @Size(max = 500, message = "La observación no puede superar los 500 caracteres.")
        String observacion
) {
}
