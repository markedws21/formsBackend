package com.proyecto.formsbackend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import java.util.List;

/** Propiedades propias de la aplicación (prefijo "app" en application.properties). */
@ConfigurationProperties(prefix = "app")
public record AppProperties(Jwt jwt, Archivos archivos, Correo correo, Cors cors) {

    /**
     * @param secreto           clave HMAC en Base64 (mínimo 32 bytes decodificados)
     * @param expiracionMinutos duración del token
     */
    public record Jwt(String secreto, long expiracionMinutos) {
    }

    /**
     * @param directorio          carpeta donde se guardan los adjuntos
     * @param tamanoMaximoBytes   tamaño máximo por archivo
     * @param extensiones         extensiones permitidas, en minúsculas
     */
    public record Archivos(String directorio, long tamanoMaximoBytes, List<String> extensiones) {
    }

    /**
     * @param remitente       dirección "from" de los correos
     * @param habilitado      si es false no se intenta enviar (las notificaciones quedan pendientes)
     * @param maxIntentos     intentos de envío antes de dejar de reintentar
     */
    public record Correo(String remitente, boolean habilitado, int maxIntentos) {
    }

    /** @param origenes orígenes permitidos para el frontend (por ejemplo http://localhost:4200) */
    public record Cors(List<String> origenes) {
    }
}
