package com.proyecto.formsbackend.repositorio;

import com.proyecto.formsbackend.modelo.EstadoRequerimiento;
import com.proyecto.formsbackend.modelo.Plataforma;
import com.proyecto.formsbackend.modelo.TipoRequerimiento;
import java.time.LocalDate;

public record FiltroRequerimiento(
        EstadoRequerimiento estado,
        TipoRequerimiento tipo,
        Plataforma plataforma,
        Integer paisId,
        Long responsableId,
        Long solicitanteId,
        LocalDate desde,
        LocalDate hasta,
        String codigo,
        boolean sinAsignar
) {

    public static FiltroRequerimiento vacio() {
        return new FiltroRequerimiento(null, null, null, null, null, null, null, null, null, false);
    }

    public FiltroRequerimiento conSolicitante(Long id) {
        return new FiltroRequerimiento(estado, tipo, plataforma, paisId, responsableId, id, desde, hasta, codigo,
                sinAsignar);
    }

    public FiltroRequerimiento conEstado(EstadoRequerimiento nuevoEstado) {
        return new FiltroRequerimiento(nuevoEstado, tipo, plataforma, paisId, responsableId, solicitanteId, desde,
                hasta, codigo, sinAsignar);
    }

    public FiltroRequerimiento soloSinAsignar() {
        return new FiltroRequerimiento(estado, tipo, plataforma, paisId, null, solicitanteId, desde, hasta, codigo,
                true);
    }
}
