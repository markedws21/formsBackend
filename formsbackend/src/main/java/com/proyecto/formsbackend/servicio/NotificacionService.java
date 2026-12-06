package com.proyecto.formsbackend.servicio;

import com.proyecto.formsbackend.api.dto.NotificacionResponse;
import com.proyecto.formsbackend.excepcion.RecursoNoEncontradoException;
import com.proyecto.formsbackend.modelo.CanalNotificacion;
import com.proyecto.formsbackend.modelo.EstadoRequerimiento;
import com.proyecto.formsbackend.modelo.Notificacion;
import com.proyecto.formsbackend.modelo.Requerimiento;
import com.proyecto.formsbackend.modelo.Usuario;
import com.proyecto.formsbackend.repositorio.NotificacionRepository;
import com.proyecto.formsbackend.seguridad.UsuarioAutenticado;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Crea las notificaciones de la plataforma (HU16) y deja en cola los correos (HU12).
 * Los correos se envían después del commit, en segundo plano: si el servidor de correo falla,
 * la operación principal ya quedó guardada y el correo queda registrado para reintento.
 */
@Service
public class NotificacionService {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final NotificacionRepository notificacionRepository;
    private final ApplicationEventPublisher eventos;

    public NotificacionService(NotificacionRepository notificacionRepository, ApplicationEventPublisher eventos) {
        this.notificacionRepository = notificacionRepository;
        this.eventos = eventos;
    }

    // ---------------------------------------------------------------- eventos del negocio

    /** Copia de la solicitud al analista si marcó "copia al correo" (HU03 CA3). */
    @Transactional
    public void registroRequerimiento(Requerimiento rq) {
        if (!rq.isCopiaCorreo()) {
            return;
        }
        String asunto = "Copia de su solicitud " + rq.getCodigo();
        String mensaje = "Registró el " + rq.getTipo().name().toLowerCase() + " " + rq.getCodigo()
                + " en la plataforma " + rq.getPlataforma() + ". Descripción: " + recortar(rq.getDescripcion(), 600);
        notificar(rq.getSolicitante(), rq, asunto, mensaje, true, false);
    }

    /** Asignación del RQ: avisa al analista (HU10 CA3) y al desarrollador responsable. */
    @Transactional
    public void asignacion(Requerimiento rq, String observacion) {
        String detalle = "Responsable: " + rq.getResponsable().getNombreCompleto()
                + ". Prioridad: " + rq.getPrioridad()
                + ". Días de desarrollo: " + rq.getDiasDesarrollo()
                + ". Fechas: " + rq.getFechaInicio().format(FECHA) + " al " + rq.getFechaFin().format(FECHA)
                + ". Estado: " + rq.getEstado() + "."
                + (vacio(observacion) ? "" : " Observación: " + observacion);
        notificar(rq.getSolicitante(), rq, rq.getCodigo() + " fue asignado", detalle, true, true);
        notificar(rq.getResponsable(), rq, "Se le asignó " + rq.getCodigo(), detalle, true, true);
    }

    /** Cambio de estado: avisa al analista por correo y en la plataforma (HU12 CA1). */
    @Transactional
    public void cambioEstado(Requerimiento rq, EstadoRequerimiento anterior, String observacion) {
        StringBuilder mensaje = new StringBuilder()
                .append("El ").append(rq.getCodigo()).append(" pasó de ").append(anterior)
                .append(" a ").append(rq.getEstado()).append('.');
        if (rq.getResponsable() != null) {
            mensaje.append(" Responsable: ").append(rq.getResponsable().getNombreCompleto()).append('.');
        }
        if (rq.getFechaInicio() != null && rq.getFechaFin() != null) {
            mensaje.append(" Fechas: ").append(rq.getFechaInicio().format(FECHA))
                    .append(" al ").append(rq.getFechaFin().format(FECHA)).append('.');
        }
        if (!vacio(observacion)) {
            mensaje.append(" Observación: ").append(observacion);
        }
        notificar(rq.getSolicitante(), rq, rq.getCodigo() + " cambió a " + rq.getEstado(),
                mensaje.toString(), true, true);
    }

    /** Nuevo comentario: avisa a la otra parte (HU13 CA2). */
    @Transactional
    public void comentario(Requerimiento rq, Usuario autor, List<Usuario> destinatarios, String contenido) {
        String asunto = "Nuevo comentario en " + rq.getCodigo();
        String mensaje = autor.getNombreCompleto() + " comentó: " + recortar(contenido, 500);
        for (Usuario destinatario : destinatarios) {
            notificar(destinatario, rq, asunto, mensaje, true, true);
        }
    }

    // ---------------------------------------------------------------- campana de la plataforma

    @Transactional(readOnly = true)
    public List<NotificacionResponse> listar(UsuarioAutenticado actor, boolean soloNoLeidas) {
        List<Notificacion> lista = soloNoLeidas
                ? notificacionRepository.findByUsuarioIdAndCanalAndLeidaFalseOrderByFechaCreacionDescIdDesc(
                        actor.id(), CanalNotificacion.PLATAFORMA)
                : notificacionRepository.findByUsuarioIdAndCanalOrderByFechaCreacionDescIdDesc(
                        actor.id(), CanalNotificacion.PLATAFORMA);
        return lista.stream().map(NotificacionResponse::desdeEntidad).toList();
    }

    @Transactional(readOnly = true)
    public long contarNoLeidas(UsuarioAutenticado actor) {
        return notificacionRepository.countByUsuarioIdAndCanalAndLeidaFalse(actor.id(), CanalNotificacion.PLATAFORMA);
    }

    @Transactional
    public NotificacionResponse marcarLeida(Long id, UsuarioAutenticado actor) {
        Notificacion notificacion = notificacionRepository.findByIdAndUsuarioId(id, actor.id())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la notificación " + id + "."));
        notificacion.marcarLeida();
        return NotificacionResponse.desdeEntidad(notificacion);
    }

    @Transactional
    public int marcarTodasLeidas(UsuarioAutenticado actor) {
        List<Notificacion> pendientes = notificacionRepository
                .findByUsuarioIdAndCanalAndLeidaFalseOrderByFechaCreacionDescIdDesc(actor.id(), CanalNotificacion.PLATAFORMA);
        pendientes.forEach(Notificacion::marcarLeida);
        return pendientes.size();
    }

    // ---------------------------------------------------------------- interno

    private void notificar(Usuario destinatario, Requerimiento rq, String asunto, String mensaje,
                           boolean porCorreo, boolean enPlataforma) {
        String asuntoFinal = recortar(asunto, 200);
        String mensajeFinal = recortar(mensaje, 1000);
        if (enPlataforma) {
            notificacionRepository.save(new Notificacion(destinatario, rq, CanalNotificacion.PLATAFORMA,
                    asuntoFinal, mensajeFinal));
        }
        if (porCorreo) {
            Notificacion correo = notificacionRepository.save(new Notificacion(destinatario, rq,
                    CanalNotificacion.EMAIL, asuntoFinal, mensajeFinal));
            eventos.publishEvent(new CorreosPendientesEvent(List.of(correo.getId())));
        }
    }

    private static boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }

    private static String recortar(String texto, int max) {
        if (texto == null) {
            return "";
        }
        return texto.length() <= max ? texto : texto.substring(0, max - 3) + "...";
    }

    /** Evento con los IDs de correos recién creados; se procesa después del commit. */
    public record CorreosPendientesEvent(List<Long> notificacionIds) {
    }
}
