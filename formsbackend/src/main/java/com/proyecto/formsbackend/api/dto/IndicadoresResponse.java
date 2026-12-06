package com.proyecto.formsbackend.api.dto;

import com.proyecto.formsbackend.modelo.EstadoRequerimiento;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

@Schema(description = "Indicadores del dashboard del coordinador (HU14)")
public record IndicadoresResponse(
        @Schema(example = "57") long totalRequerimientos,
        Map<EstadoRequerimiento, Long> porEstado,
        @Schema(description = "Días promedio entre el registro y el paso a TERMINADO; null si no hay terminados",
                example = "4.5")
        Double tiempoPromedioAtencionDias,
        List<CargaDesarrollador> cargaPorDesarrollador
) {

    @Schema(description = "RQ asignados a un desarrollador")
    public record CargaDesarrollador(
            ReferenciaResponse desarrollador,
            @Schema(description = "RQ asignados no finalizados", example = "3") long activos,
            @Schema(description = "Total de RQ asignados en el periodo", example = "8") long total
    ) {
    }
}
