package com.proyecto.formsbackend.modelo;

public enum Prioridad {
    ALTA(1),
    MEDIA(2),
    BAJA(3);

    private final int orden;

    Prioridad(int orden) {
        this.orden = orden;
    }

    /** Menor valor = se atiende antes. */
    public int getOrden() {
        return orden;
    }
}
