package com.proyecto.formsbackend.excepcion;

/** Datos de entrada inconsistentes que no cubre Bean Validation, p. ej. fecha fin antes de inicio (HTTP 400). */
public class DatosInvalidosException extends RuntimeException {

    public DatosInvalidosException(String mensaje) {
        super(mensaje);
    }
}
