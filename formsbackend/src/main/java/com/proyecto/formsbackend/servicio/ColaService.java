package com.proyecto.formsbackend.servicio;

import com.proyecto.formsbackend.modelo.EstadoRequerimiento;
import com.proyecto.formsbackend.modelo.Prioridad;
import com.proyecto.formsbackend.modelo.Requerimiento;
import com.proyecto.formsbackend.repositorio.RequerimientoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Cálculo de la posición en la cola de atención (HU06).
 * La cola la forman los RQ PENDIENTES, ordenados por prioridad (ALTA, MEDIA, BAJA, sin prioridad al final),
 * luego por fecha de registro (el más antiguo primero) y por ID para desempatar.
 */
@Service
public class ColaService {

    static final Comparator<Requerimiento> ORDEN_COLA = Comparator
            .comparingInt((Requerimiento r) -> ordenDe(r.getPrioridad()))
            .thenComparing(Requerimiento::getFechaRegistro, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(Requerimiento::getId, Comparator.nullsLast(Comparator.naturalOrder()));

    private final RequerimientoRepository requerimientoRepository;

    public ColaService(RequerimientoRepository requerimientoRepository) {
        this.requerimientoRepository = requerimientoRepository;
    }

    /** Posiciones de todos los RQ pendientes, consultando la base de datos. */
    @Transactional(readOnly = true)
    public Map<Long, PosicionCola> calcularActual() {
        return calcular(requerimientoRepository.findByEstado(EstadoRequerimiento.PENDIENTE));
    }

    /** Calcula las posiciones de una lista de RQ; ignora los que no están pendientes. */
    public Map<Long, PosicionCola> calcular(List<Requerimiento> requerimientos) {
        List<Requerimiento> cola = requerimientos.stream()
                .filter(r -> r.getEstado() == EstadoRequerimiento.PENDIENTE)
                .sorted(ORDEN_COLA)
                .toList();
        Map<Long, PosicionCola> posiciones = new HashMap<>();
        for (int i = 0; i < cola.size(); i++) {
            posiciones.put(cola.get(i).getId(), new PosicionCola(i + 1, cola.size()));
        }
        return posiciones;
    }

    /** Posición 1-based dentro de una cola de {@code total} elementos, p. ej. "2 de 7". */
    public record PosicionCola(int posicion, int total) {

        @Override
        public String toString() {
            return posicion + " de " + total;
        }
    }

    private static int ordenDe(Prioridad prioridad) {
        return prioridad == null ? Integer.MAX_VALUE : prioridad.getOrden();
    }
}
