package com.proyecto.formsbackend.api.dto;

import com.proyecto.formsbackend.modelo.EstadoRequerimiento;
import com.proyecto.formsbackend.modelo.Plataforma;
import com.proyecto.formsbackend.modelo.Prioridad;
import com.proyecto.formsbackend.modelo.Requerimiento;
import com.proyecto.formsbackend.modelo.TipoRequerimiento;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "Fila del listado de requerimientos (bandeja, Mis RQ, histórico)")
public record RequerimientoResumenResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "RQ-0001") String codigo,
        @Schema(example = "RQ") TipoRequerimiento tipo,
        @Schema(example = "WEB") Plataforma plataforma,
        String descripcion,
        ReferenciaResponse pais,
        ReferenciaResponse cuenta,
        ReferenciaResponse canal,
        ReferenciaResponse solicitante,
        ReferenciaResponse responsable,
        @Schema(example = "PENDIENTE") EstadoRequerimiento estado,
        @Schema(example = "ALTA") Prioridad prioridad,
        @Schema(example = "3") Integer diasDesarrollo,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        LocalDateTime fechaRegistro,
        @Schema(description = "Posición en la cola (solo RQ pendientes)", example = "2") Integer posicionCola,
        @Schema(description = "Total de RQ en la cola (solo RQ pendientes)", example = "7") Integer totalCola
) {

    public static RequerimientoResumenResponse desdeEntidad(Requerimiento r) {
        return desdeEntidad(r, null, null);
    }

    public static RequerimientoResumenResponse desdeEntidad(Requerimiento r, Integer posicion, Integer total) {
        return new RequerimientoResumenResponse(r.getId(), r.getCodigo(), r.getTipo(), r.getPlataforma(),
                r.getDescripcion(), ReferenciaResponse.de(r.getPais()), ReferenciaResponse.de(r.getCuenta()),
                ReferenciaResponse.de(r.getCanal()), ReferenciaResponse.de(r.getSolicitante()),
                ReferenciaResponse.de(r.getResponsable()), r.getEstado(), r.getPrioridad(),
                r.getDiasDesarrollo(), r.getFechaInicio(), r.getFechaFin(), r.getFechaRegistro(),
                posicion, total);
    }
}
