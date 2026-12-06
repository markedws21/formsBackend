package com.proyecto.formsbackend.api.dto;

import com.proyecto.formsbackend.modelo.Comentario;
import com.proyecto.formsbackend.modelo.RolNombre;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Comentario de un RQ")
public record ComentarioResponse(
        Long id,
        ReferenciaResponse autor,
        @Schema(example = "ANALISTA") RolNombre rolAutor,
        String contenido,
        LocalDateTime fecha
) {

    public static ComentarioResponse desdeEntidad(Comentario c) {
        return new ComentarioResponse(c.getId(), ReferenciaResponse.de(c.getUsuario()),
                c.getUsuario().getRol().getNombre(), c.getContenido(), c.getFecha());
    }
}
