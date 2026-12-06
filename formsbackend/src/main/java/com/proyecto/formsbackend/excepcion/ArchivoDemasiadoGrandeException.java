package com.proyecto.formsbackend.excepcion;

/** El archivo supera el tamaño máximo permitido (HTTP 413). */
public class ArchivoDemasiadoGrandeException extends RuntimeException {

    public ArchivoDemasiadoGrandeException(String mensaje) {
        super(mensaje);
    }
}
