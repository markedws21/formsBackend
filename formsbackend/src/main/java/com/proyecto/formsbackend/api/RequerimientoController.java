package com.proyecto.formsbackend.api;

import com.proyecto.formsbackend.api.dto.AdjuntoResponse;
import com.proyecto.formsbackend.api.dto.AsignacionRequest;
import com.proyecto.formsbackend.api.dto.CambioEstadoRequest;
import com.proyecto.formsbackend.api.dto.ErrorResponse;
import com.proyecto.formsbackend.api.dto.MisRequerimientosResponse;
import com.proyecto.formsbackend.api.dto.PaginaResponse;
import com.proyecto.formsbackend.api.dto.RequerimientoDetalleResponse;
import com.proyecto.formsbackend.api.dto.RequerimientoRequest;
import com.proyecto.formsbackend.api.dto.RequerimientoResumenResponse;
import com.proyecto.formsbackend.api.dto.ResumenBandejaResponse;
import com.proyecto.formsbackend.config.OpenApiConfig;
import com.proyecto.formsbackend.excepcion.DatosInvalidosException;
import com.proyecto.formsbackend.modelo.EstadoRequerimiento;
import com.proyecto.formsbackend.modelo.Plataforma;
import com.proyecto.formsbackend.modelo.TipoRequerimiento;
import com.proyecto.formsbackend.repositorio.FiltroRequerimiento;
import com.proyecto.formsbackend.seguridad.UsuarioAutenticado;
import com.proyecto.formsbackend.servicio.AdjuntoService;
import com.proyecto.formsbackend.servicio.ExportacionService;
import com.proyecto.formsbackend.servicio.RequerimientoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/requerimientos")
@Tag(name = OpenApiConfig.ETIQUETA_REQUERIMIENTOS)
public class RequerimientoController {

    private static final MediaType EXCEL =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final RequerimientoService requerimientoService;
    private final ExportacionService exportacionService;

    public RequerimientoController(RequerimientoService requerimientoService,
                                   ExportacionService exportacionService) {
        this.requerimientoService = requerimientoService;
        this.exportacionService = exportacionService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ANALISTA')")
    @Operation(summary = "Registrar RQ o incidencia con adjuntos (HU03, HU04)",
            description = "multipart/form-data: los campos del formulario y, opcionalmente, uno o más archivos "
                    + "en la parte 'archivos' (pdf, xlsx, docx, png, jpg; máx. 10 MB c/u).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "RQ registrado en estado PENDIENTE"),
            @ApiResponse(responseCode = "400", description = "Campos obligatorios vacíos o extensión no permitida",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Algún elemento de catálogo está desactivado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "413", description = "Archivo mayor a 10 MB",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<RequerimientoDetalleResponse> registrar(
            @Valid @ModelAttribute RequerimientoRequest datos,
            @RequestPart(value = "archivos", required = false) List<MultipartFile> archivos,
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado actor) {
        RequerimientoDetalleResponse creado = requerimientoService.registrar(datos, archivos, actor);
        return ResponseEntity.created(URI.create("/api/requerimientos/" + creado.id())).body(creado);
    }

    @GetMapping("/mis-rq")
    @PreAuthorize("hasRole('ANALISTA')")
    @Operation(summary = "Mis RQ e histórico del analista (HU05, HU06, HU07)",
            description = "Contadores por estado, posición en cola de los pendientes y filtros opcionales.")
    public MisRequerimientosResponse misRequerimientos(
            @RequestParam(required = false) EstadoRequerimiento estado,
            @RequestParam(required = false) TipoRequerimiento tipo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado actor) {
        return requerimientoService.misRequerimientos(filtroAnalista(estado, tipo, desde, hasta), actor);
    }

    @GetMapping("/mis-rq/exportar")
    @PreAuthorize("hasRole('ANALISTA')")
    @Operation(summary = "Exportar histórico a Excel (HU07)")
    public ResponseEntity<byte[]> exportar(
            @RequestParam(required = false) EstadoRequerimiento estado,
            @RequestParam(required = false) TipoRequerimiento tipo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado actor) {
        byte[] excel = exportacionService.exportarRequerimientos(
                requerimientoService.historicoParaExportar(filtroAnalista(estado, tipo, desde, hasta), actor));
        return ResponseEntity.ok()
                .contentType(EXCEL)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("historico-rq.xlsx").build().toString())
                .body(excel);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('COORDINADOR', 'DESARROLLADOR')")
    @Operation(summary = "Bandeja de RQ paginada con filtros (HU09)",
            description = "Ordenada por fecha de registro (más reciente primero) salvo que se indique 'sort'.")
    public PaginaResponse<RequerimientoResumenResponse> bandeja(
            @RequestParam(required = false) EstadoRequerimiento estado,
            @RequestParam(required = false) TipoRequerimiento tipo,
            @RequestParam(required = false) Plataforma plataforma,
            @RequestParam(required = false) Integer paisId,
            @RequestParam(required = false) Long responsableId,
            @Parameter(description = "Búsqueda parcial por código", example = "RQ-00")
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @Parameter(description = "true: solo RQ sin responsable. No se combina con responsableId")
            @RequestParam(defaultValue = "false") boolean sinAsignar,
            @ParameterObject @PageableDefault(size = 10, sort = "fechaRegistro", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return requerimientoService.bandeja(
                filtroBandeja(estado, tipo, plataforma, paisId, responsableId, codigo, desde, hasta, sinAsignar),
                pageable);
    }

    @GetMapping("/resumen")
    @PreAuthorize("hasAnyRole('COORDINADOR', 'DESARROLLADOR')")
    @Operation(summary = "Cantidades por estado para las tarjetas de la bandeja (HU09)",
            description = "Acepta los mismos filtros que la bandeja, salvo estado y paginación. "
                    + "'sinAsignar' cuenta los RQ sin responsable con esos filtros, ignorando responsableId.")
    public ResumenBandejaResponse resumenBandeja(
            @RequestParam(required = false) TipoRequerimiento tipo,
            @RequestParam(required = false) Plataforma plataforma,
            @RequestParam(required = false) Integer paisId,
            @RequestParam(required = false) Long responsableId,
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return requerimientoService.resumenBandeja(
                filtroBandeja(null, tipo, plataforma, paisId, responsableId, codigo, desde, hasta, false));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle del RQ con adjuntos y línea de tiempo (HU08)",
            description = "Un analista solo puede ver sus propios RQ.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Detalle del RQ"),
            @ApiResponse(responseCode = "403", description = "El RQ pertenece a otro analista",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "RQ no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public RequerimientoDetalleResponse detalle(
            @PathVariable Long id,
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado actor) {
        return requerimientoService.detalle(id, actor);
    }

    @PutMapping("/{id}/asignacion")
    @PreAuthorize("hasRole('COORDINADOR')")
    @Operation(summary = "Asignar y planificar RQ (HU10)",
            description = "Registra responsable, prioridad, días y fechas; opcionalmente cambia el estado. "
                    + "Queda en el historial y se notifica al analista y al responsable.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Planificación guardada"),
            @ApiResponse(responseCode = "400", description = "Fecha fin anterior a la fecha de inicio u otros datos inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "RQ finalizado, responsable no válido o transición no permitida",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public RequerimientoDetalleResponse asignar(
            @PathVariable Long id, @Valid @RequestBody AsignacionRequest request,
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado actor) {
        return requerimientoService.asignar(id, request, actor);
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('COORDINADOR', 'DESARROLLADOR')")
    @Operation(summary = "Cambiar estado del RQ (HU11, HU12)",
            description = "Aplica la máquina de estados, registra el historial y notifica al analista por correo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado actualizado"),
            @ApiResponse(responseCode = "403", description = "El desarrollador no es el responsable del RQ",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Transición no permitida",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public RequerimientoDetalleResponse cambiarEstado(
            @PathVariable Long id, @Valid @RequestBody CambioEstadoRequest request,
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado actor) {
        return requerimientoService.cambiarEstado(id, request, actor);
    }

    @PostMapping(value = "/{id}/adjuntos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Agregar adjuntos a un RQ existente (HU04)")
    public List<AdjuntoResponse> agregarAdjuntos(
            @PathVariable Long id,
            @RequestPart("archivos") List<MultipartFile> archivos,
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado actor) {
        return requerimientoService.agregarAdjuntos(id, archivos, actor);
    }

    @GetMapping("/{id}/adjuntos/{adjuntoId}")
    @Operation(summary = "Descargar un adjunto (HU04)")
    public ResponseEntity<Resource> descargarAdjunto(
            @PathVariable Long id, @PathVariable Long adjuntoId,
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado actor) {
        AdjuntoService.ArchivoDescarga archivo = requerimientoService.descargarAdjunto(id, adjuntoId, actor);
        MediaType tipo = archivo.tipoMime() == null
                ? MediaType.APPLICATION_OCTET_STREAM : MediaType.parseMediaType(archivo.tipoMime());
        return ResponseEntity.ok()
                .contentType(tipo)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(archivo.nombre(), StandardCharsets.UTF_8).build().toString())
                .body(archivo.recurso());
    }

    private static FiltroRequerimiento filtroBandeja(EstadoRequerimiento estado, TipoRequerimiento tipo,
            Plataforma plataforma, Integer paisId, Long responsableId, String codigo, LocalDate desde,
            LocalDate hasta, boolean sinAsignar) {
        if (sinAsignar && responsableId != null) {
            throw new DatosInvalidosException("No se puede filtrar por responsable y sin asignar a la vez.");
        }
        return new FiltroRequerimiento(estado, tipo, plataforma, paisId, responsableId, null, desde, hasta, codigo,
                sinAsignar);
    }

    private static FiltroRequerimiento filtroAnalista(EstadoRequerimiento estado, TipoRequerimiento tipo,
                                                      LocalDate desde, LocalDate hasta) {
        return new FiltroRequerimiento(estado, tipo, null, null, null, null, desde, hasta, null, false);
    }
}
