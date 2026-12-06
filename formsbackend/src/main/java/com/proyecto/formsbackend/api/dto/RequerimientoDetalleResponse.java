package com.proyecto.formsbackend.api.dto;

import com.proyecto.formsbackend.modelo.EstadoRequerimiento;
import com.proyecto.formsbackend.modelo.Plataforma;
import com.proyecto.formsbackend.modelo.Prioridad;
import com.proyecto.formsbackend.modelo.Requerimiento;
import com.proyecto.formsbackend.modelo.TipoRequerimiento;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Schema(description = "Detalle completo del RQ con adjuntos y línea de tiempo (HU08)")
public record RequerimientoDetalleResponse(
        Long id,
        @Schema(example = "RQ-0001") String codigo,
        TipoRequerimiento tipo,
        Plataforma plataforma,
        String descripcion,
        ReferenciaResponse pais,
        ReferenciaResponse direccion,
        ReferenciaResponse gerenteIc,
        ReferenciaResponse cuenta,
        ReferenciaResponse canal,
        ReferenciaResponse solicitante,
        @Schema(example = "mtorres@luckyrq.test") String emailSolicitante,
        ReferenciaResponse responsable,
        EstadoRequerimiento estado,
        @Schema(description = "Estados a los que puede pasar desde el estado actual")
        Set<EstadoRequerimiento> estadosSiguientes,
        Prioridad prioridad,
        Integer diasDesarrollo,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        boolean copiaCorreo,
        LocalDateTime fechaRegistro,
        LocalDateTime fechaActualizacion,
        Integer posicionCola,
        Integer totalCola,
        List<AdjuntoResponse> adjuntos,
        List<HistorialEstadoResponse> historial
) {

    public static RequerimientoDetalleResponse desdeEntidad(Requerimiento r, Integer posicion, Integer total,
                                                            List<AdjuntoResponse> adjuntos,
                                                            List<HistorialEstadoResponse> historial) {
        return new RequerimientoDetalleResponse(r.getId(), r.getCodigo(), r.getTipo(), r.getPlataforma(),
                r.getDescripcion(), ReferenciaResponse.de(r.getPais()), ReferenciaResponse.de(r.getDireccion()),
                ReferenciaResponse.de(r.getGerenteIc()), ReferenciaResponse.de(r.getCuenta()),
                ReferenciaResponse.de(r.getCanal()), ReferenciaResponse.de(r.getSolicitante()),
                r.getSolicitante().getEmail(), ReferenciaResponse.de(r.getResponsable()), r.getEstado(),
                r.getEstado().siguientesPermitidos(), r.getPrioridad(), r.getDiasDesarrollo(),
                r.getFechaInicio(), r.getFechaFin(), r.isCopiaCorreo(), r.getFechaRegistro(),
                r.getFechaActualizacion(), posicion, total, adjuntos, historial);
    }
}
