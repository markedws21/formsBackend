package com.proyecto.formsbackend.modelo;

import java.util.EnumSet;
import java.util.Set;

public enum EstadoRequerimiento {
    PENDIENTE,
    EN_PROCESO,
    VALIDACION,
    TERMINADO,
    CANCELADO;

    public Set<EstadoRequerimiento> siguientesPermitidos() {
        return switch (this) {
            case PENDIENTE -> EnumSet.of(EN_PROCESO, CANCELADO);
            case EN_PROCESO -> EnumSet.of(VALIDACION, CANCELADO);
            case VALIDACION -> EnumSet.of(TERMINADO, EN_PROCESO, CANCELADO);
            case TERMINADO, CANCELADO -> EnumSet.noneOf(EstadoRequerimiento.class);
        };
    }

    public boolean puedeCambiarA(EstadoRequerimiento destino) {
        return siguientesPermitidos().contains(destino);
    }

    public boolean esFinal() {
        return this == TERMINADO || this == CANCELADO;
    }
}
