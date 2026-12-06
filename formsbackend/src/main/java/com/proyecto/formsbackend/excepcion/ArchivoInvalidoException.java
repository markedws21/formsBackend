package com.proyecto.formsbackend.excepcion;

/** Archivo adjunto vacío o con extensión no permitida (HTTP 400). */
public class ArchivoInvalidoException extends RuntimeException {

    public ArchivoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
