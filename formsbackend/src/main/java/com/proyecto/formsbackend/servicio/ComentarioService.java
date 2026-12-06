package com.proyecto.formsbackend.servicio;

import com.proyecto.formsbackend.api.dto.ComentarioRequest;
import com.proyecto.formsbackend.api.dto.ComentarioResponse;
import com.proyecto.formsbackend.excepcion.RecursoNoEncontradoException;
import com.proyecto.formsbackend.modelo.Comentario;
import com.proyecto.formsbackend.modelo.Requerimiento;
import com.proyecto.formsbackend.modelo.RolNombre;
import com.proyecto.formsbackend.modelo.Usuario;
import com.proyecto.formsbackend.repositorio.ComentarioRepository;
import com.proyecto.formsbackend.repositorio.UsuarioRepository;
import com.proyecto.formsbackend.seguridad.UsuarioAutenticado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/** Comentarios entre el analista y el equipo (HU13). */
@Service
public class ComentarioService {

    private final ComentarioRepository comentarioRepository;
    private final UsuarioRepository usuarioRepository;
    private final RequerimientoService requerimientoService;
    private final NotificacionService notificacionService;
    private final PermisoRequerimiento permisos;

    public ComentarioService(ComentarioRepository comentarioRepository, UsuarioRepository usuarioRepository,
                             RequerimientoService requerimientoService, NotificacionService notificacionService,
                             PermisoRequerimiento permisos) {
        this.comentarioRepository = comentarioRepository;
        this.usuarioRepository = usuarioRepository;
        this.requerimientoService = requerimientoService;
        this.notificacionService = notificacionService;
        this.permisos = permisos;
    }

    @Transactional(readOnly = true)
    public List<ComentarioResponse> listar(Long requerimientoId, UsuarioAutenticado actor) {
        Requerimiento rq = requerimientoService.obtener(requerimientoId);
        permisos.verificarLectura(rq, actor);
        return comentarioRepository.findByRequerimientoIdOrderByFechaAscIdAsc(requerimientoId).stream()
                .map(ComentarioResponse::desdeEntidad)
                .toList();
    }

    @Transactional
    public ComentarioResponse crear(Long requerimientoId, ComentarioRequest request, UsuarioAutenticado actor) {
        Requerimiento rq = requerimientoService.obtener(requerimientoId);
        permisos.verificarLectura(rq, actor);
        Usuario autor = usuarioRepository.findById(actor.id())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario " + actor.id() + "."));
        Comentario comentario = comentarioRepository.save(new Comentario(rq, autor, request.contenido().trim()));
        notificacionService.comentario(rq, autor, destinatarios(rq, autor), comentario.getContenido());
        return ComentarioResponse.desdeEntidad(comentario);
    }

    /**
     * "La otra parte" (HU13 CA2): si comenta el analista se avisa al responsable
     * (o a los coordinadores si aún no hay responsable); si comenta el equipo se avisa al analista.
     */
    private List<Usuario> destinatarios(Requerimiento rq, Usuario autor) {
        if (rq.esSolicitante(autor.getId())) {
            if (rq.getResponsable() != null) {
                return List.of(rq.getResponsable());
            }
            return usuarioRepository.findByRolNombreOrderByNombresAscApellidosAsc(RolNombre.COORDINADOR).stream()
                    .filter(Usuario::isActivo)
                    .toList();
        }
        return List.of(rq.getSolicitante());
    }
}
