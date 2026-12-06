package com.proyecto.formsbackend.excepcion;

/** El usuario está autenticado pero no puede acceder a ese recurso concreto (HTTP 403). */
public class AccesoDenegadoException extends RuntimeException {

    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
