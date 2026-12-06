package com.proyecto.formsbackend.api.dto;

import com.proyecto.formsbackend.modelo.RolNombre;
import com.proyecto.formsbackend.modelo.Usuario;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Usuario del sistema")
public record UsuarioResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "María") String nombres,
        @Schema(example = "Torres Ríos") String apellidos,
        @Schema(example = "María Torres Ríos") String nombreCompleto,
        @Schema(example = "mtorres@luckyrq.test") String email,
        @Schema(example = "ANALISTA") RolNombre rol,
        @Schema(example = "true") boolean activo,
        LocalDateTime fechaCreacion
) {

    public static UsuarioResponse desdeEntidad(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombres(), u.getApellidos(), u.getNombreCompleto(),
                u.getEmail(), u.getRol().getNombre(), u.isActivo(), u.getFechaCreacion());
    }
}
