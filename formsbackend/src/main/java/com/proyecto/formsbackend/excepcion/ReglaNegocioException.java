package com.proyecto.formsbackend.excepcion;

/** La operación viola una regla del negocio (HTTP 409). */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
