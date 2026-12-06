package com.proyecto.formsbackend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

/**
 * Documentación Swagger en /swagger-ui.html. Para probar endpoints protegidos:
 * 1) POST /api/auth/login, 2) copiar el token, 3) botón "Authorize".
 * No se fija la URL del servidor: Swagger usa el host desde el que se abre.
 */
@Configuration
public class OpenApiConfig {

    public static final String ETIQUETA_AUTH = "Autenticación";
    public static final String ETIQUETA_USUARIOS = "Usuarios";
    public static final String ETIQUETA_CATALOGOS = "Catálogos";
    public static final String ETIQUETA_REQUERIMIENTOS = "Requerimientos";
    public static final String ETIQUETA_COMENTARIOS = "Comentarios";
    public static final String ETIQUETA_NOTIFICACIONES = "Notificaciones";
    public static final String ETIQUETA_REPORTES = "Reportes";

    private static final String ESQUEMA_JWT = "bearerAuth";

    @Bean
    public OpenAPI documentacionLuckyRq() {
        return new OpenAPI()
                .info(new Info()
                        .title("LuckyRQ API")
                        .version("1.0.0")
                        .description("API REST para registrar, asignar, dar seguimiento y cerrar requerimientos "
                                + "e incidencias. Roles: ANALISTA, COORDINADOR y DESARROLLADOR."))
                .components(new Components().addSecuritySchemes(ESQUEMA_JWT, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_JWT))
                .tags(List.of(
                        new Tag().name(ETIQUETA_AUTH).description("Inicio de sesión con JWT"),
                        new Tag().name(ETIQUETA_USUARIOS).description("Gestión de usuarios y roles (coordinador)"),
                        new Tag().name(ETIQUETA_CATALOGOS).description("Catálogos del formulario de registro"),
                        new Tag().name(ETIQUETA_REQUERIMIENTOS).description("Registro, seguimiento y atención de RQ"),
                        new Tag().name(ETIQUETA_COMENTARIOS).description("Comentarios entre analista y equipo"),
                        new Tag().name(ETIQUETA_NOTIFICACIONES).description("Notificaciones en la plataforma"),
                        new Tag().name(ETIQUETA_REPORTES).description("Indicadores del dashboard")));
    }
}
