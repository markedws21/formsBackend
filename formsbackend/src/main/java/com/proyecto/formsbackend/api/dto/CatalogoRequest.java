package com.proyecto.formsbackend.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos de un elemento de catálogo")
public record CatalogoRequest(
        @Schema(example = "Chile", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres.")
        String nombre,
        @Schema(description = "Si se omite al crear queda activo; al editar se conserva el valor actual",
                example = "true")
        Boolean activo
) {
}
