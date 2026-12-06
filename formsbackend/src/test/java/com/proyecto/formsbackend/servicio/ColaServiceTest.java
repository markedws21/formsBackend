package com.proyecto.formsbackend.servicio;

import com.proyecto.formsbackend.modelo.EstadoRequerimiento;
import com.proyecto.formsbackend.modelo.Prioridad;
import com.proyecto.formsbackend.modelo.Requerimiento;
import com.proyecto.formsbackend.modelo.RolNombre;
import com.proyecto.formsbackend.modelo.Usuario;
import com.proyecto.formsbackend.repositorio.RequerimientoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Cálculo de la posición en cola (HU06, CP08). */
class ColaServiceTest {

    private final RequerimientoRepository repositorio = mock(RequerimientoRepository.class);
    private final ColaService colaService = new ColaService(repositorio);
    private final Usuario analista = Fixtures.usuario(1, RolNombre.ANALISTA);

    private Requerimiento rq(long id, Prioridad prioridad) {
        Requerimiento r = Fixtures.requerimiento(id, analista);
        ReflectionTestUtils.setField(r, "prioridad", prioridad);
        return r;
    }

    @Test
    void ordenaPorPrioridadYLuegoPorFechaDeRegistro() {
        // Las fechas de registro crecen con el id: 1 es el más antiguo.
        Requerimiento sinPrioridadAntiguo = rq(1, null);
        Requerimiento bajaAntigua = rq(2, Prioridad.BAJA);
        Requerimiento altaReciente = rq(5, Prioridad.ALTA);
        Requerimiento altaAntigua = rq(3, Prioridad.ALTA);
        Requerimiento media = rq(4, Prioridad.MEDIA);

        Map<Long, ColaService.PosicionCola> posiciones = colaService.calcular(
                List.of(sinPrioridadAntiguo, bajaAntigua, altaReciente, altaAntigua, media));

        assertThat(posiciones.get(3L).posicion()).isEqualTo(1);
        assertThat(posiciones.get(5L).posicion()).isEqualTo(2);
        assertThat(posiciones.get(4L).posicion()).isEqualTo(3);
        assertThat(posiciones.get(2L).posicion()).isEqualTo(4);
        assertThat(posiciones.get(1L).posicion()).isEqualTo(5);
        assertThat(posiciones.values()).allMatch(p -> p.total() == 5);
        assertThat(posiciones.get(5L)).hasToString("2 de 5");
    }

    @Test
    void ignoraLosRequerimientosQueNoEstanPendientes() {
        Requerimiento pendiente = rq(1, Prioridad.MEDIA);
        Requerimiento enProceso = rq(2, Prioridad.ALTA);
        enProceso.setEstado(EstadoRequerimiento.EN_PROCESO);

        Map<Long, ColaService.PosicionCola> posiciones = colaService.calcular(List.of(pendiente, enProceso));

        assertThat(posiciones).containsOnlyKeys(1L);
        assertThat(posiciones.get(1L)).isEqualTo(new ColaService.PosicionCola(1, 1));
    }

    @Test
    void calcularActualConsultaLosPendientes() {
        when(repositorio.findByEstado(EstadoRequerimiento.PENDIENTE)).thenReturn(List.of(rq(7, null)));

        assertThat(colaService.calcularActual()).containsOnlyKeys(7L);
    }
}
