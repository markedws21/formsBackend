package com.proyecto.formsbackend.api;

import com.proyecto.formsbackend.api.dto.CatalogoRequest;
import com.proyecto.formsbackend.api.dto.CatalogoResponse;
import com.proyecto.formsbackend.config.OpenApiConfig;
import com.proyecto.formsbackend.servicio.CatalogoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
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
@RequestMapping("/api/catalogos/{tipo}")
@Tag(name = OpenApiConfig.ETIQUETA_CATALOGOS)
public class CatalogoController {

    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping
    @Operation(summary = "Listar un catálogo",
            description = "Cualquier usuario autenticado; el formulario usa soloActivos=true. "
                    + "Tipos: paises, direcciones, gerentes, cuentas, canales.")
    public List<CatalogoResponse> listar(
            @Parameter(example = "paises") @PathVariable String tipo,
            @RequestParam(defaultValue = "false") boolean soloActivos) {
        return catalogoService.listar(catalogoService.resolverTipo(tipo), soloActivos);
    }

    @PostMapping
    @PreAuthorize("hasRole('COORDINADOR')")
    @Operation(summary = "Crear elemento de catálogo (HU15)")
    public ResponseEntity<CatalogoResponse> crear(@Parameter(example = "paises") @PathVariable String tipo,
                                                  @Valid @RequestBody CatalogoRequest request) {
        CatalogoResponse creado = catalogoService.crear(catalogoService.resolverTipo(tipo), request);
        return ResponseEntity.created(URI.create("/api/catalogos/" + tipo + "/" + creado.id())).body(creado);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('COORDINADOR')")
    @Operation(summary = "Editar o desactivar elemento de catálogo (HU15)",
            description = "Un elemento desactivado deja de mostrarse en el formulario, pero se conserva en los RQ históricos.")
    public CatalogoResponse actualizar(@Parameter(example = "paises") @PathVariable String tipo,
                                       @PathVariable Integer id, @Valid @RequestBody CatalogoRequest request) {
        return catalogoService.actualizar(catalogoService.resolverTipo(tipo), id, request);
    }
}
