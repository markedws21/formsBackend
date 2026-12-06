package com.proyecto.formsbackend.servicio;

import com.proyecto.formsbackend.api.dto.IndicadoresResponse;
import com.proyecto.formsbackend.api.dto.ReferenciaResponse;
import com.proyecto.formsbackend.modelo.EstadoRequerimiento;
import com.proyecto.formsbackend.modelo.HistorialEstado;
import com.proyecto.formsbackend.modelo.Requerimiento;
import com.proyecto.formsbackend.modelo.Usuario;
import com.proyecto.formsbackend.repositorio.FiltroRequerimiento;
import com.proyecto.formsbackend.repositorio.HistorialEstadoRepository;
import com.proyecto.formsbackend.repositorio.RequerimientoRepository;
import com.proyecto.formsbackend.repositorio.RequerimientoSpecs;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

/** Indicadores del dashboard del coordinador (HU14). */
@Service
public class ReporteService {

    private final RequerimientoRepository requerimientoRepository;
    private final HistorialEstadoRepository historialRepository;

    public ReporteService(RequerimientoRepository requerimientoRepository,
                          HistorialEstadoRepository historialRepository) {
        this.requerimientoRepository = requerimientoRepository;
        this.historialRepository = historialRepository;
    }

    /**
     * @param desde  fecha de registro inicial (inclusive), opcional
     * @param hasta  fecha de registro final (inclusive), opcional
     * @param paisId país, opcional
     */
    @Transactional(readOnly = true)
    public IndicadoresResponse indicadores(LocalDate desde, LocalDate hasta, Integer paisId) {
        FiltroRequerimiento filtro = new FiltroRequerimiento(null, null, null, paisId, null, null, desde, hasta, null);
        List<Requerimiento> lista = requerimientoRepository.findAll(RequerimientoSpecs.filtrar(filtro), Sort.by("id"));

        Map<EstadoRequerimiento, Long> porEstado = new EnumMap<>(EstadoRequerimiento.class);
        for (EstadoRequerimiento estado : EstadoRequerimiento.values()) {
            porEstado.put(estado, lista.stream().filter(r -> r.getEstado() == estado).count());
        }
        return new IndicadoresResponse(lista.size(), porEstado, tiempoPromedio(lista), carga(lista));
    }

    /** Días promedio entre el registro y el paso a TERMINADO, redondeado a un decimal. */
    private Double tiempoPromedio(List<Requerimiento> lista) {
        Map<Long, Requerimiento> terminados = new LinkedHashMap<>();
        lista.stream().filter(r -> r.getEstado() == EstadoRequerimiento.TERMINADO)
                .forEach(r -> terminados.put(r.getId(), r));
        if (terminados.isEmpty()) {
            return null;
        }
        OptionalDouble promedio = historialRepository
                .findByRequerimientoIdInAndEstadoNuevo(terminados.keySet(), EstadoRequerimiento.TERMINADO).stream()
                .mapToDouble((HistorialEstado h) -> {
                    Requerimiento rq = terminados.get(h.getRequerimiento().getId());
                    return Duration.between(rq.getFechaRegistro(), h.getFechaCambio()).toMinutes() / (60.0 * 24);
                })
                .average();
        return promedio.isPresent() ? Math.round(promedio.getAsDouble() * 10) / 10.0 : null;
    }

    private List<IndicadoresResponse.CargaDesarrollador> carga(List<Requerimiento> lista) {
        Map<Long, Usuario> desarrolladores = new LinkedHashMap<>();
        Map<Long, long[]> conteo = new LinkedHashMap<>();
        for (Requerimiento r : lista) {
            Usuario responsable = r.getResponsable();
            if (responsable == null) {
                continue;
            }
            desarrolladores.putIfAbsent(responsable.getId(), responsable);
            long[] valores = conteo.computeIfAbsent(responsable.getId(), k -> new long[2]);
            if (!r.getEstado().esFinal()) {
                valores[0]++;
            }
            valores[1]++;
        }
        return desarrolladores.values().stream()
                .map(d -> new IndicadoresResponse.CargaDesarrollador(ReferenciaResponse.de(d),
                        conteo.get(d.getId())[0], conteo.get(d.getId())[1]))
                .sorted(Comparator.comparingLong(IndicadoresResponse.CargaDesarrollador::activos).reversed())
                .toList();
    }
}
