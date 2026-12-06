package com.proyecto.formsbackend.api;

import com.proyecto.formsbackend.api.dto.IndicadoresResponse;
import com.proyecto.formsbackend.config.OpenApiConfig;
import com.proyecto.formsbackend.servicio.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/reportes")
@PreAuthorize("hasRole('COORDINADOR')")
@Tag(name = OpenApiConfig.ETIQUETA_REPORTES)
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @GetMapping("/indicadores")
    @Operation(summary = "Indicadores de atención (HU14)",
            description = "Total, RQ por estado, tiempo promedio de atención y carga por desarrollador. "
                    + "Filtros opcionales por periodo (fecha de registro) y país.")
    public IndicadoresResponse indicadores(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) Integer paisId) {
        return reporteService.indicadores(desde, hasta, paisId);
    }
}
