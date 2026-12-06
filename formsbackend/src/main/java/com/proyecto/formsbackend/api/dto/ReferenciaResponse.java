package com.proyecto.formsbackend.api.dto;

import com.proyecto.formsbackend.modelo.Catalogo;
import com.proyecto.formsbackend.modelo.Usuario;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Referencia breve a otro recurso (catálogo o usuario)")
public record ReferenciaResponse(
        @Schema(example = "1") Number id,
        @Schema(example = "Perú") String nombre
) {

    public static ReferenciaResponse de(Catalogo catalogo) {
        return catalogo == null ? null : new ReferenciaResponse(catalogo.getId(), catalogo.getNombre());
    }

    public static ReferenciaResponse de(Usuario usuario) {
        return usuario == null ? null : new ReferenciaResponse(usuario.getId(), usuario.getNombreCompleto());
    }
}
