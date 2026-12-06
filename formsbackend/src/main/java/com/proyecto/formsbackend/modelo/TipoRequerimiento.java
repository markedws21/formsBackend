package com.proyecto.formsbackend.modelo;

public enum TipoRequerimiento {
    RQ("RQ"),
    INCIDENCIA("INC");

    private final String prefijo;

    TipoRequerimiento(String prefijo) {
        this.prefijo = prefijo;
    }

    /** Prefijo del código correlativo: RQ-0001 o INC-0001. */
    public String getPrefijo() {
        return prefijo;
    }
}
