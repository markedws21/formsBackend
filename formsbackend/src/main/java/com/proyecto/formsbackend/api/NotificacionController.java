package com.proyecto.formsbackend.api;

import com.proyecto.formsbackend.api.dto.NotificacionResponse;
import com.proyecto.formsbackend.config.OpenApiConfig;
import com.proyecto.formsbackend.seguridad.UsuarioAutenticado;
import com.proyecto.formsbackend.servicio.NotificacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notificaciones")
@Tag(name = OpenApiConfig.ETIQUETA_NOTIFICACIONES)
public class NotificacionController {

    private final NotificacionService notificacionService;

    public NotificacionController(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

    @GetMapping
    @Operation(summary = "Mis notificaciones de la plataforma (HU16)")
    public List<NotificacionResponse> listar(@RequestParam(defaultValue = "false") boolean soloNoLeidas,
                                             @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado actor) {
        return notificacionService.listar(actor, soloNoLeidas);
    }

    @GetMapping("/no-leidas/contador")
    @Operation(summary = "Contador de la campana (HU16)")
    public Map<String, Long> contador(@Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado actor) {
        return Map.of("noLeidas", notificacionService.contarNoLeidas(actor));
    }

    @PatchMapping("/{id}/leida")
    @Operation(summary = "Marcar una notificación como leída (HU16)")
    public NotificacionResponse marcarLeida(@PathVariable Long id,
                                            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado actor) {
        return notificacionService.marcarLeida(id, actor);
    }

    @PatchMapping("/leidas")
    @Operation(summary = "Marcar todas mis notificaciones como leídas")
    public Map<String, Integer> marcarTodas(@Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado actor) {
        return Map.of("marcadas", notificacionService.marcarTodasLeidas(actor));
    }
}
