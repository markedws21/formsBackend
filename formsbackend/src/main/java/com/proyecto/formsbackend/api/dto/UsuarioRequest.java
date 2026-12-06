package com.proyecto.formsbackend.api.dto;

import com.proyecto.formsbackend.modelo.RolNombre;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para crear o editar un usuario")
public record UsuarioRequest(
        @Schema(example = "María", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Los nombres son obligatorios.")
        @Size(max = 100, message = "Los nombres no pueden superar los 100 caracteres.")
        String nombres,
        @Schema(example = "Torres Ríos", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Los apellidos son obligatorios.")
        @Size(max = 100, message = "Los apellidos no pueden superar los 100 caracteres.")
        String apellidos,
        @Schema(example = "mtorres@luckyrq.test", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "El correo es obligatorio.")
        @Email(message = "El correo no tiene un formato válido.")
        @Size(max = 150, message = "El correo no puede superar los 150 caracteres.")
        String email,
        @Schema(description = "Obligatoria al crear; al editar, si se envía vacía se conserva la actual",
                example = "Lucky2026!")
        @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres.")
        String password,
        @Schema(example = "ANALISTA", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "El rol es obligatorio.")
        RolNombre rol
) {
}
