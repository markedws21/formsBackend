package com.proyecto.formsbackend.servicio;

import com.proyecto.formsbackend.config.AppProperties;
import com.proyecto.formsbackend.modelo.CanalNotificacion;
import com.proyecto.formsbackend.modelo.EstadoEnvio;
import com.proyecto.formsbackend.modelo.Notificacion;
import com.proyecto.formsbackend.modelo.Requerimiento;
import com.proyecto.formsbackend.modelo.RolNombre;
import com.proyecto.formsbackend.modelo.Usuario;
import com.proyecto.formsbackend.repositorio.NotificacionRepository;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;
import org.thymeleaf.ITemplateEngine;
import org.thymeleaf.context.IContext;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Envío de correos y registro de fallos para reintento (HU12 CA1 y CA2). */
class CorreoServiceTest {

    private final NotificacionRepository repositorio = mock(NotificacionRepository.class);
    private final JavaMailSender mailSender = mock(JavaMailSender.class);
    private final ITemplateEngine plantillas = mock(ITemplateEngine.class);
    @SuppressWarnings("unchecked")
    private final ObjectProvider<JavaMailSender> proveedor = mock(ObjectProvider.class);

    private Notificacion correo;

    private CorreoService servicio(boolean habilitado) {
        AppProperties propiedades = new AppProperties(null, null,
                new AppProperties.Correo("LuckyRQ <no-reply@luckyrq.test>", habilitado, 3), null);
        return new CorreoService(repositorio, proveedor, plantillas, propiedades);
    }

    @BeforeEach
    void preparar() {
        Usuario analista = Fixtures.usuario(1, RolNombre.ANALISTA);
        Requerimiento rq = Fixtures.requerimiento(10, analista);
        rq.planificar(Fixtures.usuario(3, RolNombre.DESARROLLADOR), null, 2,
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 3));
        correo = new Notificacion(analista, rq, CanalNotificacion.EMAIL, "RQ-10 cambió", "Mensaje");
        ReflectionTestUtils.setField(correo, "id", 50L);

        when(repositorio.findById(50L)).thenReturn(Optional.of(correo));
        when(proveedor.getIfAvailable()).thenReturn(mailSender);
        when(proveedor.getObject()).thenReturn(mailSender);
        when(mailSender.createMimeMessage()).thenReturn(new MimeMessage(Session.getInstance(new Properties())));
        when(plantillas.process(eq("correo/notificacion"), any(IContext.class))).thenReturn("<p>html</p>");
    }

    @Test
    void enviaElCorreoYLoMarcaEnviado() {
        servicio(true).enviar(50L);

        verify(mailSender).send(any(MimeMessage.class));
        assertThat(correo.getEstadoEnvio()).isEqualTo(EstadoEnvio.ENVIADO);
        assertThat(correo.getIntentos()).isEqualTo(1);
        assertThat(correo.getFechaEnvio()).isNotNull();
    }

    @Test
    void siElServidorFallaQuedaFallidoParaReintentoSinPropagarError() {
        doThrow(new MailSendException("SMTP caído")).when(mailSender).send(any(MimeMessage.class));

        servicio(true).enviar(50L);

        assertThat(correo.getEstadoEnvio()).isEqualTo(EstadoEnvio.FALLIDO);
        assertThat(correo.getIntentos()).isEqualTo(1);
    }

    @Test
    void noEnviaSiElCorreoEstaDeshabilitado() {
        servicio(false).enviar(50L);

        verify(mailSender, never()).send(any(MimeMessage.class));
        assertThat(correo.getEstadoEnvio()).isEqualTo(EstadoEnvio.PENDIENTE);
    }

    @Test
    void noReenviaUnCorreoYaEnviado() {
        correo.marcarEnviada();

        servicio(true).enviar(50L);

        verify(mailSender, never()).send(any(MimeMessage.class));
    }

    @Test
    void ignoraNotificacionesDePlataforma() {
        Notificacion plataforma = new Notificacion(correo.getUsuario(), null, CanalNotificacion.PLATAFORMA, "a", "b");
        when(repositorio.findById(60L)).thenReturn(Optional.of(plataforma));

        servicio(true).enviar(60L);

        verify(mailSender, never()).send(any(MimeMessage.class));
        assertThat(plataforma.getEstadoEnvio()).isEqualTo(EstadoEnvio.NO_APLICA);
    }

    @Test
    void listaLosCorreosPendientesDeReintento() {
        when(repositorio.findByCanalAndEstadoEnvioInAndIntentosLessThanAndFechaCreacionBefore(
                eq(CanalNotificacion.EMAIL), any(), anyInt(), any())).thenReturn(List.of(correo));

        assertThat(servicio(true).pendientesDeReintento()).containsExactly(50L);
    }

    @Test
    void elProcesadorReintentaSoloSiElCorreoEstaHabilitado() {
        CorreoService correoService = mock(CorreoService.class);
        EnvioCorreoProcesador procesador = new EnvioCorreoProcesador(correoService);
        when(correoService.habilitado()).thenReturn(true);
        when(correoService.pendientesDeReintento()).thenReturn(List.of(1L, 2L));

        procesador.reintentarPendientes();
        procesador.alCrearCorreos(new NotificacionService.CorreosPendientesEvent(List.of(3L)));

        verify(correoService).enviar(1L);
        verify(correoService).enviar(2L);
        verify(correoService).enviar(3L);
    }
}
