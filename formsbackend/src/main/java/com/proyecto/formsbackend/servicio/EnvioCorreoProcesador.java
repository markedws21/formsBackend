package com.proyecto.formsbackend.servicio;

import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Dispara el envío de correos fuera de la transacción del negocio:
 * en segundo plano tras el commit y, periódicamente, para reintentar los fallidos (HU12 CA2).
 */
@Component
public class EnvioCorreoProcesador {

    private final CorreoService correoService;

    public EnvioCorreoProcesador(CorreoService correoService) {
        this.correoService = correoService;
    }

    @Async
    @TransactionalEventListener(fallbackExecution = true)
    public void alCrearCorreos(NotificacionService.CorreosPendientesEvent evento) {
        evento.notificacionIds().forEach(correoService::enviar);
    }

    @Scheduled(fixedDelayString = "${app.correo.reintento-ms:300000}",
            initialDelayString = "${app.correo.reintento-ms:300000}")
    public void reintentarPendientes() {
        if (correoService.habilitado()) {
            correoService.pendientesDeReintento().forEach(correoService::enviar);
        }
    }
}
