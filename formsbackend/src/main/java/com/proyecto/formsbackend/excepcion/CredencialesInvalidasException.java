package com.proyecto.formsbackend.excepcion;

/** Correo o contraseña incorrectos, o usuario desactivado (HTTP 401). */
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException(String mensaje) {
        super(mensaje);
    }
}
