package com.proyecto.formsbackend.modelo;

public enum EstadoEnvio {
    /** Correo en cola, aún no enviado. */
    PENDIENTE,
    ENVIADO,
    /** Falló el envío; se reintentará hasta el máximo de intentos. */
    FALLIDO,
    /** Notificaciones de plataforma: no se envían por correo. */
    NO_APLICA
}
