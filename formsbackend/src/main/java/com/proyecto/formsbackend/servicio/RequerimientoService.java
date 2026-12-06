package com.proyecto.formsbackend.servicio;

import com.proyecto.formsbackend.api.dto.AdjuntoResponse;
import com.proyecto.formsbackend.api.dto.AsignacionRequest;
import com.proyecto.formsbackend.api.dto.CambioEstadoRequest;
import com.proyecto.formsbackend.api.dto.HistorialEstadoResponse;
import com.proyecto.formsbackend.api.dto.MisRequerimientosResponse;
import com.proyecto.formsbackend.api.dto.PaginaResponse;
import com.proyecto.formsbackend.api.dto.RequerimientoDetalleResponse;
import com.proyecto.formsbackend.api.dto.RequerimientoRequest;
import com.proyecto.formsbackend.api.dto.RequerimientoResumenResponse;
import com.proyecto.formsbackend.excepcion.DatosInvalidosException;
import com.proyecto.formsbackend.excepcion.RecursoNoEncontradoException;
import com.proyecto.formsbackend.excepcion.ReglaNegocioException;
import com.proyecto.formsbackend.modelo.Canal;
import com.proyecto.formsbackend.modelo.Cuenta;
import com.proyecto.formsbackend.modelo.Direccion;
import com.proyecto.formsbackend.modelo.EstadoRequerimiento;
import com.proyecto.formsbackend.modelo.GerenteIc;
import com.proyecto.formsbackend.modelo.HistorialEstado;
import com.proyecto.formsbackend.modelo.Pais;
import com.proyecto.formsbackend.modelo.Requerimiento;
import com.proyecto.formsbackend.modelo.RolNombre;
import com.proyecto.formsbackend.modelo.TipoCatalogo;
import com.proyecto.formsbackend.modelo.TipoRequerimiento;
import com.proyecto.formsbackend.modelo.Usuario;
import com.proyecto.formsbackend.repositorio.CorrelativoRepository;
import com.proyecto.formsbackend.repositorio.FiltroRequerimiento;
import com.proyecto.formsbackend.repositorio.HistorialEstadoRepository;
import com.proyecto.formsbackend.repositorio.RequerimientoRepository;
import com.proyecto.formsbackend.repositorio.RequerimientoSpecs;
import com.proyecto.formsbackend.repositorio.UsuarioRepository;
import com.proyecto.formsbackend.seguridad.UsuarioAutenticado;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Ciclo de vida del requerimiento: registro (HU03), seguimiento del analista (HU05, HU06, HU07),
 * detalle (HU08), bandeja (HU09), asignación (HU10) y cambios de estado (HU11).
 */
@Service
public class RequerimientoService {

    private static final Sort ORDEN_REGISTRO_DESC = Sort.by(Sort.Direction.DESC, "fechaRegistro", "id");

    private final RequerimientoRepository requerimientoRepository;
    private final CorrelativoRepository correlativoRepository;
    private final UsuarioRepository usuarioRepository;
    private final HistorialEstadoRepository historialRepository;
    private final CatalogoService catalogoService;
    private final AdjuntoService adjuntoService;
    private final NotificacionService notificacionService;
    private final ColaService colaService;
    private final PermisoRequerimiento permisos;

    public RequerimientoService(RequerimientoRepository requerimientoRepository,
                                CorrelativoRepository correlativoRepository,
                                UsuarioRepository usuarioRepository,
                                HistorialEstadoRepository historialRepository,
                                CatalogoService catalogoService,
                                AdjuntoService adjuntoService,
                                NotificacionService notificacionService,
                                ColaService colaService,
                                PermisoRequerimiento permisos) {
        this.requerimientoRepository = requerimientoRepository;
        this.correlativoRepository = correlativoRepository;
        this.usuarioRepository = usuarioRepository;
        this.historialRepository = historialRepository;
        this.catalogoService = catalogoService;
        this.adjuntoService = adjuntoService;
        this.notificacionService = notificacionService;
        this.colaService = colaService;
        this.permisos = permisos;
    }

    // ------------------------------------------------------------------ HU03 / HU04

    @Transactional
    public RequerimientoDetalleResponse registrar(RequerimientoRequest request, List<MultipartFile> archivos,
                                                  UsuarioAutenticado actor) {
        adjuntoService.validar(archivos);
        Usuario solicitante = usuario(actor.id());
        Pais pais = catalogoService.obtenerActivo(TipoCatalogo.PAISES, request.paisId());
        Direccion direccion = catalogoService.obtenerActivo(TipoCatalogo.DIRECCIONES, request.direccionId());
        GerenteIc gerente = catalogoService.obtenerActivo(TipoCatalogo.GERENTES, request.gerenteIcId());
        Cuenta cuenta = catalogoService.obtenerActivo(TipoCatalogo.CUENTAS, request.cuentaId());
        Canal canal = catalogoService.obtenerActivo(TipoCatalogo.CANALES, request.canalId());

        Requerimiento rq = requerimientoRepository.save(new Requerimiento(
                generarCodigo(request.tipo()), request.tipo(), request.plataforma(), request.descripcion().trim(),
                pais, direccion, gerente, cuenta, canal, solicitante, Boolean.TRUE.equals(request.copiaCorreo())));
        historialRepository.save(new HistorialEstado(rq, null, EstadoRequerimiento.PENDIENTE, solicitante,
                "Registro del requerimiento."));
        adjuntoService.guardar(rq, archivos);
        notificacionService.registroRequerimiento(rq);
        return detalle(rq);
    }

    /** Siguiente código del tipo (RQ-0001, INC-0001), con la fila del correlativo bloqueada. */
    String generarCodigo(TipoRequerimiento tipo) {
        var correlativo = correlativoRepository.bloquearPorTipo(tipo.name())
                .orElseThrow(() -> new IllegalStateException("Falta el correlativo para el tipo " + tipo));
        return String.format("%s-%04d", tipo.getPrefijo(), correlativo.siguiente());
    }

    // ------------------------------------------------------------------ HU05 / HU06 / HU07

    @Transactional(readOnly = true)
    public MisRequerimientosResponse misRequerimientos(FiltroRequerimiento filtro, UsuarioAutenticado actor) {
        List<Requerimiento> propios = requerimientoRepository.findAll(
                RequerimientoSpecs.filtrar(FiltroRequerimiento.vacio().conSolicitante(actor.id())), ORDEN_REGISTRO_DESC);
        Map<EstadoRequerimiento, Long> resumen = new EnumMap<>(EstadoRequerimiento.class);
        for (EstadoRequerimiento estado : EstadoRequerimiento.values()) {
            resumen.put(estado, propios.stream().filter(r -> r.getEstado() == estado).count());
        }
        Map<Long, ColaService.PosicionCola> cola = colaService.calcularActual();
        List<RequerimientoResumenResponse> filtrados = buscar(filtro.conSolicitante(actor.id())).stream()
                .map(r -> resumen(r, cola))
                .toList();
        return new MisRequerimientosResponse(resumen, filtrados);
    }

    /**
     * RQ del analista con los filtros del histórico, para exportarlos a Excel (HU07 CA2).
     * Las relaciones que usa la exportación llegan cargadas por el @EntityGraph del repositorio.
     */
    @Transactional(readOnly = true)
    public List<Requerimiento> historicoParaExportar(FiltroRequerimiento filtro, UsuarioAutenticado actor) {
        return buscar(filtro.conSolicitante(actor.id()));
    }

    // ------------------------------------------------------------------ HU09

    @Transactional(readOnly = true)
    public PaginaResponse<RequerimientoResumenResponse> bandeja(FiltroRequerimiento filtro, Pageable pageable) {
        Page<Requerimiento> pagina = requerimientoRepository.findAll(RequerimientoSpecs.filtrar(filtro), pageable);
        Map<Long, ColaService.PosicionCola> cola = colaService.calcularActual();
        return PaginaResponse.de(pagina, r -> resumen(r, cola));
    }

    // ------------------------------------------------------------------ HU08

    @Transactional(readOnly = true)
    public RequerimientoDetalleResponse detalle(Long id, UsuarioAutenticado actor) {
        Requerimiento rq = obtener(id);
        permisos.verificarLectura(rq, actor);
        return detalle(rq);
    }

    // ------------------------------------------------------------------ HU04 (adjuntos de un RQ existente)

    @Transactional
    public List<AdjuntoResponse> agregarAdjuntos(Long id, List<MultipartFile> archivos, UsuarioAutenticado actor) {
        Requerimiento rq = obtener(id);
        permisos.verificarLectura(rq, actor);
        if (archivos == null || archivos.stream().allMatch(a -> a == null || a.isEmpty())) {
            throw new DatosInvalidosException("Debe adjuntar al menos un archivo.");
        }
        return adjuntoService.guardar(rq, archivos);
    }

    @Transactional(readOnly = true)
    public AdjuntoService.ArchivoDescarga descargarAdjunto(Long id, Long adjuntoId, UsuarioAutenticado actor) {
        permisos.verificarLectura(obtener(id), actor);
        return adjuntoService.descargar(id, adjuntoId);
    }

    // ------------------------------------------------------------------ HU10

    @Transactional
    public RequerimientoDetalleResponse asignar(Long id, AsignacionRequest request, UsuarioAutenticado actor) {
        Requerimiento rq = obtener(id);
        if (rq.getEstado().esFinal()) {
            throw new ReglaNegocioException("No se puede asignar un requerimiento en estado " + rq.getEstado() + ".");
        }
        if (request.fechaFin().isBefore(request.fechaInicio())) {
            throw new DatosInvalidosException("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }
        Usuario responsable = usuarioRepository.findById(request.responsableId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un usuario con el ID " + request.responsableId() + "."));
        if (!responsable.tieneRol(RolNombre.DESARROLLADOR)) {
            throw new ReglaNegocioException("El responsable debe tener el rol DESARROLLADOR.");
        }
        if (!responsable.isActivo()) {
            throw new ReglaNegocioException("El desarrollador " + responsable.getNombreCompleto() + " está desactivado.");
        }

        EstadoRequerimiento anterior = rq.getEstado();
        rq.planificar(responsable, request.prioridad(), request.diasDesarrollo(),
                request.fechaInicio(), request.fechaFin());
        if (request.estado() != null && request.estado() != anterior) {
            validarTransicion(rq, request.estado());
            rq.setEstado(request.estado());
        }
        String observacion = textoAsignacion(rq, request.observacion());
        historialRepository.save(new HistorialEstado(rq, anterior, rq.getEstado(), usuario(actor.id()), observacion));
        notificacionService.asignacion(rq, request.observacion());
        return detalle(rq);
    }

    // ------------------------------------------------------------------ HU11 / HU12

    @Transactional
    public RequerimientoDetalleResponse cambiarEstado(Long id, CambioEstadoRequest request, UsuarioAutenticado actor) {
        Requerimiento rq = obtener(id);
        permisos.verificarCambioEstado(rq, actor);
        EstadoRequerimiento anterior = rq.getEstado();
        validarTransicion(rq, request.estado());
        rq.setEstado(request.estado());
        historialRepository.save(new HistorialEstado(rq, anterior, request.estado(), usuario(actor.id()),
                vacioANull(request.observacion())));
        notificacionService.cambioEstado(rq, anterior, request.observacion());
        return detalle(rq);
    }

    /** Aplica las reglas de la máquina de estados (HU11 CA2). */
    void validarTransicion(Requerimiento rq, EstadoRequerimiento destino) {
        EstadoRequerimiento actual = rq.getEstado();
        if (actual == destino) {
            throw new ReglaNegocioException("El requerimiento ya se encuentra en estado " + actual + ".");
        }
        if (actual.esFinal()) {
            throw new ReglaNegocioException("No se permite modificar un requerimiento " + actual + ".");
        }
        if (!actual.puedeCambiarA(destino)) {
            throw new ReglaNegocioException("No se permite pasar de " + actual + " a " + destino
                    + ". Estados permitidos: " + actual.siguientesPermitidos() + ".");
        }
        if (destino != EstadoRequerimiento.CANCELADO && rq.getResponsable() == null) {
            throw new ReglaNegocioException("Debe asignar un responsable antes de pasar el requerimiento a " + destino + ".");
        }
    }

    // ------------------------------------------------------------------ apoyo

    @Transactional(readOnly = true)
    public Requerimiento obtener(Long id) {
        return requerimientoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un requerimiento con el ID " + id + "."));
    }

    private List<Requerimiento> buscar(FiltroRequerimiento filtro) {
        return requerimientoRepository.findAll(RequerimientoSpecs.filtrar(filtro), ORDEN_REGISTRO_DESC);
    }

    private RequerimientoDetalleResponse detalle(Requerimiento rq) {
        List<AdjuntoResponse> adjuntos = adjuntoService.listar(rq.getId());
        List<HistorialEstadoResponse> historial = historialRepository
                .findByRequerimientoIdOrderByFechaCambioAscIdAsc(rq.getId()).stream()
                .map(HistorialEstadoResponse::desdeEntidad)
                .toList();
        ColaService.PosicionCola posicion = rq.getEstado() == EstadoRequerimiento.PENDIENTE
                ? colaService.calcularActual().get(rq.getId()) : null;
        return RequerimientoDetalleResponse.desdeEntidad(rq,
                posicion == null ? null : posicion.posicion(),
                posicion == null ? null : posicion.total(),
                adjuntos, historial);
    }

    private static RequerimientoResumenResponse resumen(Requerimiento r, Map<Long, ColaService.PosicionCola> cola) {
        ColaService.PosicionCola posicion = cola.get(r.getId());
        return RequerimientoResumenResponse.desdeEntidad(r,
                posicion == null ? null : posicion.posicion(),
                posicion == null ? null : posicion.total());
    }

    private Usuario usuario(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un usuario con el ID " + id + "."));
    }

    private static String textoAsignacion(Requerimiento rq, String observacion) {
        String texto = "Asignado a " + rq.getResponsable().getNombreCompleto()
                + " (prioridad " + rq.getPrioridad() + ", " + rq.getDiasDesarrollo() + " días).";
        String extra = vacioANull(observacion);
        String completo = extra == null ? texto : texto + " " + extra;
        return completo.length() <= 500 ? completo : completo.substring(0, 497) + "...";
    }

    private static String vacioANull(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
