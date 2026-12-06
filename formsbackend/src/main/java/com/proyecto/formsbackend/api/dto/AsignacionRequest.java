package com.proyecto.formsbackend.api.dto;

import com.proyecto.formsbackend.modelo.EstadoRequerimiento;
import com.proyecto.formsbackend.modelo.Prioridad;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

@Schema(description = "Asignación y planificación de un RQ (HU10)")
public record AsignacionRequest(
        @Schema(description = "ID del desarrollador responsable", example = "4",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "El responsable es obligatorio.")
        Long responsableId,
        @Schema(example = "ALTA", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "La prioridad es obligatoria.")
        Prioridad prioridad,
        @Schema(example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Los días de desarrollo son obligatorios.")
        @Min(value = 1, message = "Los días de desarrollo deben ser al menos 1.")
        @Max(value = 365, message = "Los días de desarrollo no pueden superar 365.")
        Integer diasDesarrollo,
        @Schema(example = "2026-12-07", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "La fecha de inicio es obligatoria.")
        LocalDate fechaInicio,
        @Schema(example = "2026-12-09", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "La fecha de fin es obligatoria.")
        LocalDate fechaFin,
        @Schema(description = "Opcional: nuevo estado a aplicar junto con la asignación (por ejemplo EN_PROCESO). "
                + "Si se omite, el RQ conserva su estado actual.", example = "EN_PROCESO")
        EstadoRequerimiento estado,
        @Schema(description = "Observación para el analista",
                example = "Se revisará la exportación en el módulo de precios.")
        @Size(max = 500, message = "La observación no puede superar los 500 caracteres.")
        String observacion
) {
}
