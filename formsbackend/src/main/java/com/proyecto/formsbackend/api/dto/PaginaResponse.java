package com.proyecto.formsbackend.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;
import java.util.List;
import java.util.function.Function;

@Schema(description = "Página de resultados")
public record PaginaResponse<T>(
        List<T> contenido,
        @Schema(description = "Número de página (desde 0)", example = "0") int pagina,
        @Schema(example = "10") int tamano,
        @Schema(example = "57") long totalElementos,
        @Schema(example = "6") int totalPaginas
) {

    public static <E, T> PaginaResponse<T> de(Page<E> pagina, Function<E, T> mapeo) {
        return new PaginaResponse<>(pagina.getContent().stream().map(mapeo).toList(),
                pagina.getNumber(), pagina.getSize(), pagina.getTotalElements(), pagina.getTotalPages());
    }
}
