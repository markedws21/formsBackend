package com.proyecto.formsbackend.api;

import com.proyecto.formsbackend.api.dto.CambioActivoRequest;
import com.proyecto.formsbackend.api.dto.ErrorResponse;
import com.proyecto.formsbackend.api.dto.UsuarioRequest;
import com.proyecto.formsbackend.api.dto.UsuarioResponse;
import com.proyecto.formsbackend.config.OpenApiConfig;
import com.proyecto.formsbackend.modelo.RolNombre;
import com.proyecto.formsbackend.seguridad.UsuarioAutenticado;
import com.proyecto.formsbackend.servicio.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@PreAuthorize("hasRole('COORDINADOR')")
@Tag(name = OpenApiConfig.ETIQUETA_USUARIOS)
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @Operation(summary = "Listar usuarios", description = "Filtro opcional por rol, p. ej. DESARROLLADOR para elegir responsable.")
    public List<UsuarioResponse> listar(@RequestParam(required = false) RolNombre rol) {
        return usuarioService.listar(rol);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un usuario")
    public UsuarioResponse buscarPorId(@PathVariable Long id) {
        return usuarioService.buscarPorId(id);
    }

    @PostMapping
    @Operation(summary = "Crear usuario (HU02)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "El correo ya está registrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioRequest request) {
        UsuarioResponse creado = usuarioService.crear(request);
        return ResponseEntity.created(URI.create("/api/usuarios/" + creado.id())).body(creado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar usuario (HU02)")
    public UsuarioResponse actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequest request,
                                      @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado actor) {
        return usuarioService.actualizar(id, request, actor);
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Activar o desactivar usuario (HU02)",
            description = "Un usuario desactivado no puede iniciar sesión y su token deja de ser aceptado.")
    public UsuarioResponse cambiarActivo(@PathVariable Long id, @Valid @RequestBody CambioActivoRequest request,
                                         @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado actor) {
        return usuarioService.cambiarActivo(id, request.activo(), actor);
    }
}
