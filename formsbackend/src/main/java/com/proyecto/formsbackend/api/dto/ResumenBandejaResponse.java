package com.proyecto.formsbackend.api.dto;

import com.proyecto.formsbackend.modelo.EstadoRequerimiento;
import java.util.Map;

public record ResumenBandejaResponse(
        Map<EstadoRequerimiento, Long> porEstado,
        long total,
        long sinAsignar
) {
}
