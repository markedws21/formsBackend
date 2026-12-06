package com.proyecto.formsbackend.api.dto;

import com.proyecto.formsbackend.modelo.EstadoRequerimiento;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

@Schema(description = "Vista \"Mis RQ\" del analista: contadores por estado y listado (HU05, HU06, HU07)")
public record MisRequerimientosResponse(
        @Schema(description = "Cantidad de RQ del analista por estado (sin aplicar filtros)")
        Map<EstadoRequerimiento, Long> resumen,
        List<RequerimientoResumenResponse> requerimientos
) {
}
