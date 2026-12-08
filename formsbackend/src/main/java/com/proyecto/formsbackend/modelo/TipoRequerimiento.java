package com.proyecto.formsbackend.modelo;

public enum TipoRequerimiento {
    RQ("RQ"),
    INCIDENCIA("INC");

    private final String prefijo;

    TipoRequerimiento(String prefijo) {
        this.prefijo = prefijo;
    }

    public String getPrefijo() {
        return prefijo;
    }
}
