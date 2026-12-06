package com.proyecto.formsbackend.repositorio;

import com.proyecto.formsbackend.modelo.EstadoRequerimiento;
import com.proyecto.formsbackend.modelo.Plataforma;
import com.proyecto.formsbackend.modelo.TipoRequerimiento;
import java.time.LocalDate;

/**
 * Criterios opcionales para buscar requerimientos (bandeja, "Mis RQ", histórico, reportes).
 * Un campo en null significa "sin filtrar por ese criterio".
 */
public record FiltroRequerimiento(
        EstadoRequerimiento estado,
        TipoRequerimiento tipo,
        Plataforma plataforma,
        Integer paisId,
        Long responsableId,
        Long solicitanteId,
        LocalDate desde,
        LocalDate hasta,
        String codigo
) {

    public static FiltroRequerimiento vacio() {
        return new FiltroRequerimiento(null, null, null, null, null, null, null, null, null);
    }

    public FiltroRequerimiento conSolicitante(Long id) {
        return new FiltroRequerimiento(estado, tipo, plataforma, paisId, responsableId, id, desde, hasta, codigo);
    }
}
