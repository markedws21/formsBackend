package com.proyecto.formsbackend.servicio;

import com.proyecto.formsbackend.config.AppProperties;
import com.proyecto.formsbackend.modelo.CanalNotificacion;
import com.proyecto.formsbackend.modelo.EstadoEnvio;
import com.proyecto.formsbackend.modelo.Notificacion;
import com.proyecto.formsbackend.modelo.Requerimiento;
import com.proyecto.formsbackend.repositorio.NotificacionRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.ITemplateEngine;
import org.thymeleaf.context.Context;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;

/** Envía por SMTP los correos registrados en NOTIFICACION, con plantilla HTML Thymeleaf (HU12). */
@Service
public class CorreoService {

    private static final Logger log = LoggerFactory.getLogger(CorreoService.class);

    private final NotificacionRepository notificacionRepository;
    private final ObjectProvider<JavaMailSender> mailSender;
    private final ITemplateEngine plantillas;
    private final AppProperties.Correo config;

    public CorreoService(NotificacionRepository notificacionRepository, ObjectProvider<JavaMailSender> mailSender,
                         ITemplateEngine plantillas, AppProperties propiedades) {
        this.notificacionRepository = notificacionRepository;
        this.mailSender = mailSender;
        this.plantillas = plantillas;
        this.config = propiedades.correo();
    }

    public boolean habilitado() {
        return config.habilitado() && mailSender.getIfAvailable() != null;
    }

    /**
     * Intenta enviar un correo. Si falla, lo marca FALLIDO para reintentarlo más tarde;
     * nunca propaga el error, para no afectar la operación que generó la notificación.
     */
    @Transactional
    public void enviar(Long notificacionId) {
        if (!habilitado()) {
            return;
        }
        Notificacion notificacion = notificacionRepository.findById(notificacionId).orElse(null);
        if (notificacion == null || notificacion.getCanal() != CanalNotificacion.EMAIL
                || notificacion.getEstadoEnvio() == EstadoEnvio.ENVIADO) {
            return;
        }
        try {
            JavaMailSender sender = mailSender.getObject();
            MimeMessage mensaje = sender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mensaje, false, StandardCharsets.UTF_8.name());
            helper.setFrom(config.remitente());
            helper.setTo(notificacion.getUsuario().getEmail());
            helper.setSubject("[LuckyRQ] " + notificacion.getAsunto());
            helper.setText(renderizar(notificacion), true);
            sender.send(mensaje);
            notificacion.marcarEnviada();
        } catch (MailException | MessagingException ex) {
            notificacion.marcarFallida();
            log.warn("No se pudo enviar el correo {} (intento {}): {}", notificacionId,
                    notificacion.getIntentos(), ex.getMessage());
        }
    }

    /** IDs de correos pendientes o fallidos que aún tienen intentos disponibles. */
    @Transactional(readOnly = true)
    public List<Long> pendientesDeReintento() {
        return notificacionRepository.findByCanalAndEstadoEnvioInAndIntentosLessThanAndFechaCreacionBefore(
                        CanalNotificacion.EMAIL, EnumSet.of(EstadoEnvio.PENDIENTE, EstadoEnvio.FALLIDO),
                        config.maxIntentos(), LocalDateTime.now().minusMinutes(1))
                .stream().map(Notificacion::getId).toList();
    }

    private String renderizar(Notificacion notificacion) {
        Context contexto = new Context();
        contexto.setVariable("destinatario", notificacion.getUsuario().getNombreCompleto());
        contexto.setVariable("asunto", notificacion.getAsunto());
        contexto.setVariable("mensaje", notificacion.getMensaje());
        Requerimiento rq = notificacion.getRequerimiento();
        if (rq != null) {
            contexto.setVariable("codigo", rq.getCodigo());
            contexto.setVariable("estado", rq.getEstado());
            contexto.setVariable("responsable",
                    rq.getResponsable() == null ? "Sin asignar" : rq.getResponsable().getNombreCompleto());
            contexto.setVariable("fechaInicio", rq.getFechaInicio());
            contexto.setVariable("fechaFin", rq.getFechaFin());
        }
        return plantillas.process("correo/notificacion", contexto);
    }
}
