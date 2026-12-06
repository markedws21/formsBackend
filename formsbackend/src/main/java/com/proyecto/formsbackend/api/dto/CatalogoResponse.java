package com.proyecto.formsbackend.api.dto;

import com.proyecto.formsbackend.modelo.Catalogo;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Elemento de catálogo")
public record CatalogoResponse(
        @Schema(example = "1") Integer id,
        @Schema(example = "Perú") String nombre,
        @Schema(example = "true") boolean activo
) {

    public static CatalogoResponse desdeEntidad(Catalogo c) {
        return new CatalogoResponse(c.getId(), c.getNombre(), c.isActivo());
    }
}
