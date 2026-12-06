package com.proyecto.formsbackend.api.dto;

import com.proyecto.formsbackend.modelo.Plataforma;
import com.proyecto.formsbackend.modelo.TipoRequerimiento;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Campos del formulario "Registrar nuevo requerimiento" (HU03).
 * Se envían como multipart/form-data junto con los archivos adjuntos (HU04).
 */
@Schema(description = "Datos del formulario de registro de RQ o incidencia")
public record RequerimientoRequest(
        @Schema(example = "RQ", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "El tipo es obligatorio.")
        TipoRequerimiento tipo,
        @Schema(example = "WEB", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "La plataforma es obligatoria.")
        Plataforma plataforma,
        @Schema(example = "Se requiere agregar el filtro por canal en el reporte de quiebres de stock.",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "La descripción es obligatoria.")
        @Size(max = 4000, message = "La descripción no puede superar los 4000 caracteres.")
        String descripcion,
        @Schema(example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "El país es obligatorio.")
        Integer paisId,
        @Schema(example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "La dirección solicitante es obligatoria.")
        Integer direccionId,
        @Schema(example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "El gerente de Inteligencia Comercial es obligatorio.")
        Integer gerenteIcId,
        @Schema(example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "La cuenta es obligatoria.")
        Integer cuentaId,
        @Schema(example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "El canal es obligatorio.")
        Integer canalId,
        @Schema(description = "Enviar una copia de la solicitud al correo del analista", example = "true")
        Boolean copiaCorreo
) {
}
