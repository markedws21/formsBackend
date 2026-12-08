package com.proyecto.formsbackend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import java.util.List;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Jwt jwt, Archivos archivos, Correo correo, Cors cors) {

    public record Jwt(String secreto, long expiracionMinutos) {
    }

    public record Archivos(String directorio, long tamanoMaximoBytes, List<String> extensiones) {
    }

    public record Correo(String remitente, boolean habilitado, int maxIntentos) {
    }

    public record Cors(List<String> origenes) {
    }
}
