package com.proyecto.formsbackend.api.dto;

import com.proyecto.formsbackend.modelo.Adjunto;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Archivo adjunto de un RQ")
public record AdjuntoResponse(
        Long id,
        @Schema(example = "detalle.pdf") String nombreArchivo,
        @Schema(example = "application/pdf") String tipoMime,
        @Schema(example = "48213") Long tamanoBytes,
        @Schema(description = "Ruta para descargar el archivo",
                example = "/api/requerimientos/1/adjuntos/1") String urlDescarga
) {

    public static AdjuntoResponse desdeEntidad(Adjunto a, Long requerimientoId) {
        return new AdjuntoResponse(a.getId(), a.getNombreArchivo(), a.getTipoMime(), a.getTamanoBytes(),
                "/api/requerimientos/" + requerimientoId + "/adjuntos/" + a.getId());
    }
}
