package com.proyecto.formsbackend.api.dto;

import com.proyecto.formsbackend.modelo.Notificacion;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Notificación mostrada en la campana de la plataforma (HU16)")
public record NotificacionResponse(
        Long id,
        @Schema(example = "RQ-0001 cambió a EN_PROCESO") String asunto,
        String mensaje,
        boolean leida,
        LocalDateTime fecha,
        @Schema(description = "RQ al que lleva la notificación", example = "1") Long requerimientoId,
        @Schema(example = "RQ-0001") String codigoRequerimiento
) {

    public static NotificacionResponse desdeEntidad(Notificacion n) {
        var rq = n.getRequerimiento();
        return new NotificacionResponse(n.getId(), n.getAsunto(), n.getMensaje(), n.isLeida(),
                n.getFechaCreacion(), rq == null ? null : rq.getId(), rq == null ? null : rq.getCodigo());
    }
}
