package com.proyecto.formsbackend.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Nuevo comentario en un RQ (HU13)")
public record ComentarioRequest(
        @Schema(example = "¿El filtro debe aplicar también al reporte semanal?",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "El comentario no puede estar vacío.")
        @Size(max = 2000, message = "El comentario no puede superar los 2000 caracteres.")
        String contenido
) {
}
