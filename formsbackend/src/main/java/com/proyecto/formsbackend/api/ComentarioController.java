package com.proyecto.formsbackend.api;

import com.proyecto.formsbackend.api.dto.ComentarioRequest;
import com.proyecto.formsbackend.api.dto.ComentarioResponse;
import com.proyecto.formsbackend.config.OpenApiConfig;
import com.proyecto.formsbackend.seguridad.UsuarioAutenticado;
import com.proyecto.formsbackend.servicio.ComentarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/requerimientos/{id}/comentarios")
@Tag(name = OpenApiConfig.ETIQUETA_COMENTARIOS)
public class ComentarioController {

    private final ComentarioService comentarioService;

    public ComentarioController(ComentarioService comentarioService) {
        this.comentarioService = comentarioService;
    }

    @GetMapping
    @Operation(summary = "Listar comentarios del RQ (HU13)")
    public List<ComentarioResponse> listar(@PathVariable Long id,
                                           @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado actor) {
        return comentarioService.listar(id, actor);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar comentario (HU13)", description = "Notifica a la otra parte (analista o responsable).")
    public ComentarioResponse crear(@PathVariable Long id, @Valid @RequestBody ComentarioRequest request,
                                    @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado actor) {
        return comentarioService.crear(id, request, actor);
    }
}
