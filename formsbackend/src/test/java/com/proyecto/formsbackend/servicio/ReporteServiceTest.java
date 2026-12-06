package com.proyecto.formsbackend.servicio;

import com.proyecto.formsbackend.modelo.EstadoRequerimiento;
import com.proyecto.formsbackend.modelo.HistorialEstado;
import com.proyecto.formsbackend.modelo.Prioridad;
import com.proyecto.formsbackend.modelo.Requerimiento;
import com.proyecto.formsbackend.modelo.RolNombre;
import com.proyecto.formsbackend.modelo.Usuario;
import com.proyecto.formsbackend.repositorio.HistorialEstadoRepository;
import com.proyecto.formsbackend.repositorio.RequerimientoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.util.ReflectionTestUtils;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Cálculo de indicadores del dashboard (HU14, CP15). */
class ReporteServiceTest {

    private final RequerimientoRepository requerimientos = mock(RequerimientoRepository.class);
    private final HistorialEstadoRepository historial = mock(HistorialEstadoRepository.class);
    private final ReporteService servicio = new ReporteService(requerimientos, historial);

    private final Usuario analista = Fixtures.usuario(1, RolNombre.ANALISTA);
    private final Usuario dev1 = Fixtures.usuario(3, RolNombre.DESARROLLADOR);
    private final Usuario dev2 = Fixtures.usuario(4, RolNombre.DESARROLLADOR);

    private Requerimiento rq(long id, EstadoRequerimiento estado, Usuario responsable) {
        Requerimiento r = Fixtures.requerimiento(id, analista);
        if (responsable != null) {
            r.planificar(responsable, Prioridad.MEDIA, 1, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 2));
        }
        r.setEstado(estado);
        return r;
    }

    @SuppressWarnings("unchecked")
    private void conRequerimientos(List<Requerimiento> lista) {
        when(requerimientos.findAll(any(Specification.class), any(Sort.class))).thenReturn(lista);
    }

    @Test
    void calculaTotalesTiempoPromedioYCarga() {
        Requerimiento terminado = rq(1, EstadoRequerimiento.TERMINADO, dev1);
        Requerimiento enProceso = rq(2, EstadoRequerimiento.EN_PROCESO, dev1);
        Requerimiento validacion = rq(3, EstadoRequerimiento.VALIDACION, dev2);
        Requerimiento pendiente = rq(4, EstadoRequerimiento.PENDIENTE, null);
        conRequerimientos(List.of(terminado, enProceso, validacion, pendiente));

        // Registrado el 01/12 a las 10:00; terminado 2 días y 12 horas después.
        HistorialEstado fin = new HistorialEstado(terminado, EstadoRequerimiento.VALIDACION,
                EstadoRequerimiento.TERMINADO, dev1, null);
        ReflectionTestUtils.setField(fin, "fechaCambio", terminado.getFechaRegistro().plusHours(60));
        when(historial.findByRequerimientoIdInAndEstadoNuevo(any(), eq(EstadoRequerimiento.TERMINADO)))
                .thenReturn(List.of(fin));

        var indicadores = servicio.indicadores(null, null, null);

        assertThat(indicadores.totalRequerimientos()).isEqualTo(4);
        assertThat(indicadores.porEstado()).containsEntry(EstadoRequerimiento.TERMINADO, 1L)
                .containsEntry(EstadoRequerimiento.PENDIENTE, 1L)
                .containsEntry(EstadoRequerimiento.CANCELADO, 0L);
        assertThat(indicadores.tiempoPromedioAtencionDias()).isEqualTo(2.5);
        assertThat(indicadores.cargaPorDesarrollador()).hasSize(2);
        var primero = indicadores.cargaPorDesarrollador().get(0);
        assertThat(primero.desarrollador().id()).isEqualTo(3L);
        assertThat(primero.activos()).isEqualTo(1);
        assertThat(primero.total()).isEqualTo(2);
    }

    @Test
    void sinTerminadosElTiempoPromedioEsNulo() {
        conRequerimientos(List.of(rq(1, EstadoRequerimiento.PENDIENTE, null)));

        var indicadores = servicio.indicadores(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), 1);

        assertThat(indicadores.tiempoPromedioAtencionDias()).isNull();
        assertThat(indicadores.cargaPorDesarrollador()).isEmpty();
    }
}
