package com.proyecto.formsbackend.api.dto;

import com.proyecto.formsbackend.modelo.EstadoRequerimiento;
import com.proyecto.formsbackend.modelo.HistorialEstado;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Evento de la línea de tiempo del RQ")
public record HistorialEstadoResponse(
        Long id,
        @Schema(example = "PENDIENTE") EstadoRequerimiento estadoAnterior,
        @Schema(example = "EN_PROCESO") EstadoRequerimiento estadoNuevo,
        ReferenciaResponse usuario,
        String observacion,
        LocalDateTime fechaCambio
) {

    public static HistorialEstadoResponse desdeEntidad(HistorialEstado h) {
        return new HistorialEstadoResponse(h.getId(), h.getEstadoAnterior(), h.getEstadoNuevo(),
                ReferenciaResponse.de(h.getUsuario()), h.getObservacion(), h.getFechaCambio());
    }
}
