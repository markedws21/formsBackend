package com.proyecto.formsbackend.servicio;

import com.proyecto.formsbackend.api.dto.AsignacionRequest;
import com.proyecto.formsbackend.api.dto.CambioEstadoRequest;
import com.proyecto.formsbackend.excepcion.AccesoDenegadoException;
import com.proyecto.formsbackend.excepcion.DatosInvalidosException;
import com.proyecto.formsbackend.excepcion.ReglaNegocioException;
import com.proyecto.formsbackend.modelo.Correlativo;
import com.proyecto.formsbackend.modelo.EstadoRequerimiento;
import com.proyecto.formsbackend.modelo.HistorialEstado;
import com.proyecto.formsbackend.modelo.Prioridad;
import com.proyecto.formsbackend.modelo.Requerimiento;
import com.proyecto.formsbackend.modelo.RolNombre;
import com.proyecto.formsbackend.modelo.TipoRequerimiento;
import com.proyecto.formsbackend.modelo.Usuario;
import com.proyecto.formsbackend.repositorio.CorrelativoRepository;
import com.proyecto.formsbackend.repositorio.HistorialEstadoRepository;
import com.proyecto.formsbackend.repositorio.RequerimientoRepository;
import com.proyecto.formsbackend.repositorio.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Reglas de negocio del requerimiento: código, asignación y máquina de estados. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RequerimientoServiceTest {

    @Mock private RequerimientoRepository requerimientoRepository;
    @Mock private CorrelativoRepository correlativoRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private HistorialEstadoRepository historialRepository;
    @Mock private CatalogoService catalogoService;
    @Mock private AdjuntoService adjuntoService;
    @Mock private NotificacionService notificacionService;
    @Mock private ColaService colaService;

    private RequerimientoService servicio;

    private final Usuario analista = Fixtures.usuario(1, RolNombre.ANALISTA);
    private final Usuario coordinador = Fixtures.usuario(2, RolNombre.COORDINADOR);
    private final Usuario dev = Fixtures.usuario(3, RolNombre.DESARROLLADOR);
    private final Usuario otroDev = Fixtures.usuario(4, RolNombre.DESARROLLADOR);
    private Requerimiento rq;

    @BeforeEach
    void preparar() {
        servicio = new RequerimientoService(requerimientoRepository, correlativoRepository, usuarioRepository,
                historialRepository, catalogoService, adjuntoService, notificacionService, colaService,
                new PermisoRequerimiento());
        rq = Fixtures.requerimiento(10, analista);
        when(requerimientoRepository.findById(10L)).thenReturn(Optional.of(rq));
        when(usuarioRepository.findById(anyLong())).thenAnswer(inv -> Optional.ofNullable(switch (inv.<Long>getArgument(0).intValue()) {
            case 1 -> analista;
            case 2 -> coordinador;
            case 3 -> dev;
            case 4 -> otroDev;
            default -> null;
        }));
        when(colaService.calcularActual()).thenReturn(Map.of());
    }

    private AsignacionRequest asignacion(LocalDate inicio, LocalDate fin, EstadoRequerimiento estado) {
        return new AsignacionRequest(3L, Prioridad.ALTA, 2, inicio, fin, estado, "Observación");
    }

    // ------------------------------------------------------------ código correlativo (HU03 CA1)

    @Test
    void generaCodigoCorrelativoConPrefijoDelTipo() {
        when(correlativoRepository.bloquearPorTipo("INCIDENCIA"))
                .thenReturn(Optional.of(new Correlativo("INCIDENCIA", 56)));

        assertThat(servicio.generarCodigo(TipoRequerimiento.INCIDENCIA)).isEqualTo("INC-0057");
    }

    // ------------------------------------------------------------ asignación (HU10, CP10)

    @Test
    void asignarRechazaFechaFinAnteriorAInicio() {
        LocalDate hoy = LocalDate.of(2026, 12, 10);

        assertThatThrownBy(() -> servicio.asignar(10L, asignacion(hoy, hoy.minusDays(1), null),
                Fixtures.actor(coordinador)))
                .isInstanceOf(DatosInvalidosException.class)
                .hasMessageContaining("fecha de fin");
        verify(historialRepository, never()).save(any());
    }

    @Test
    void asignarGuardaPlanificacionRegistraHistorialYNotifica() {
        LocalDate inicio = LocalDate.of(2026, 12, 10);

        var detalle = servicio.asignar(10L, asignacion(inicio, inicio.plusDays(2), EstadoRequerimiento.EN_PROCESO),
                Fixtures.actor(coordinador));

        assertThat(rq.getResponsable()).isSameAs(dev);
        assertThat(rq.getPrioridad()).isEqualTo(Prioridad.ALTA);
        assertThat(rq.getEstado()).isEqualTo(EstadoRequerimiento.EN_PROCESO);
        assertThat(detalle.estado()).isEqualTo(EstadoRequerimiento.EN_PROCESO);
        ArgumentCaptor<HistorialEstado> historial = ArgumentCaptor.forClass(HistorialEstado.class);
        verify(historialRepository).save(historial.capture());
        assertThat(historial.getValue().getEstadoAnterior()).isEqualTo(EstadoRequerimiento.PENDIENTE);
        assertThat(historial.getValue().getEstadoNuevo()).isEqualTo(EstadoRequerimiento.EN_PROCESO);
        assertThat(historial.getValue().getObservacion()).contains("Asignado a");
        verify(notificacionService).asignacion(rq, "Observación");
    }

    @Test
    void asignarSinEstadoConservaElEstadoActual() {
        LocalDate inicio = LocalDate.of(2026, 12, 10);

        servicio.asignar(10L, asignacion(inicio, inicio, null), Fixtures.actor(coordinador));

        assertThat(rq.getEstado()).isEqualTo(EstadoRequerimiento.PENDIENTE);
    }

    @Test
    void asignarRechazaResponsableQueNoEsDesarrollador() {
        LocalDate inicio = LocalDate.of(2026, 12, 10);
        var request = new AsignacionRequest(1L, Prioridad.ALTA, 2, inicio, inicio, null, null);

        assertThatThrownBy(() -> servicio.asignar(10L, request, Fixtures.actor(coordinador)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("DESARROLLADOR");
    }

    @Test
    void asignarRechazaDesarrolladorDesactivado() {
        dev.setActivo(false);
        LocalDate inicio = LocalDate.of(2026, 12, 10);

        assertThatThrownBy(() -> servicio.asignar(10L, asignacion(inicio, inicio, null), Fixtures.actor(coordinador)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("desactivado");
    }

    @Test
    void asignarRechazaRequerimientoFinalizado() {
        rq.setEstado(EstadoRequerimiento.TERMINADO);
        LocalDate inicio = LocalDate.of(2026, 12, 10);

        assertThatThrownBy(() -> servicio.asignar(10L, asignacion(inicio, inicio, null), Fixtures.actor(coordinador)))
                .isInstanceOf(ReglaNegocioException.class);
    }

    // ------------------------------------------------------------ cambio de estado (HU11, CP11)

    private void asignarA(Usuario responsable, EstadoRequerimiento estado) {
        rq.planificar(responsable, Prioridad.MEDIA, 1, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 2));
        rq.setEstado(estado);
    }

    @Test
    void cambiarEstadoRegistraHistorialYNotificaAlAnalista() {
        asignarA(dev, EstadoRequerimiento.EN_PROCESO);

        servicio.cambiarEstado(10L, new CambioEstadoRequest(EstadoRequerimiento.VALIDACION, "Listo"),
                Fixtures.actor(dev));

        assertThat(rq.getEstado()).isEqualTo(EstadoRequerimiento.VALIDACION);
        verify(historialRepository).save(any(HistorialEstado.class));
        verify(notificacionService).cambioEstado(rq, EstadoRequerimiento.EN_PROCESO, "Listo");
    }

    @Test
    void noPermiteSalirDeTerminado() {
        asignarA(dev, EstadoRequerimiento.TERMINADO);

        assertThatThrownBy(() -> servicio.cambiarEstado(10L,
                new CambioEstadoRequest(EstadoRequerimiento.EN_PROCESO, null), Fixtures.actor(coordinador)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("TERMINADO");
        verify(notificacionService, never()).cambioEstado(any(), any(), any());
    }

    @Test
    void noPermiteSaltarEstados() {
        asignarA(dev, EstadoRequerimiento.EN_PROCESO);

        assertThatThrownBy(() -> servicio.cambiarEstado(10L,
                new CambioEstadoRequest(EstadoRequerimiento.TERMINADO, null), Fixtures.actor(coordinador)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("No se permite pasar");
    }

    @Test
    void noPermiteMismoEstado() {
        asignarA(dev, EstadoRequerimiento.EN_PROCESO);

        assertThatThrownBy(() -> servicio.cambiarEstado(10L,
                new CambioEstadoRequest(EstadoRequerimiento.EN_PROCESO, null), Fixtures.actor(coordinador)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("ya se encuentra");
    }

    @Test
    void exigeResponsableParaPasarAEnProceso() {
        assertThatThrownBy(() -> servicio.cambiarEstado(10L,
                new CambioEstadoRequest(EstadoRequerimiento.EN_PROCESO, null), Fixtures.actor(coordinador)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("responsable");
    }

    @Test
    void coordinadorPuedeCancelarUnPendienteSinResponsable() {
        servicio.cambiarEstado(10L, new CambioEstadoRequest(EstadoRequerimiento.CANCELADO, "Duplicado"),
                Fixtures.actor(coordinador));

        assertThat(rq.getEstado()).isEqualTo(EstadoRequerimiento.CANCELADO);
    }

    @Test
    void desarrolladorSoloCambiaSusPropiosRequerimientos() {
        asignarA(dev, EstadoRequerimiento.EN_PROCESO);

        assertThatThrownBy(() -> servicio.cambiarEstado(10L,
                new CambioEstadoRequest(EstadoRequerimiento.VALIDACION, null), Fixtures.actor(otroDev)))
                .isInstanceOf(AccesoDenegadoException.class);
    }

    @Test
    void analistaNoCambiaEstados() {
        asignarA(dev, EstadoRequerimiento.EN_PROCESO);

        assertThatThrownBy(() -> servicio.cambiarEstado(10L,
                new CambioEstadoRequest(EstadoRequerimiento.CANCELADO, null), Fixtures.actor(analista)))
                .isInstanceOf(AccesoDenegadoException.class);
    }

    // ------------------------------------------------------------ detalle (HU08 CA3)

    @Test
    void analistaNoVeRequerimientosDeOtros() {
        Usuario otroAnalista = Fixtures.usuario(9, RolNombre.ANALISTA);

        assertThatThrownBy(() -> servicio.detalle(10L, Fixtures.actor(otroAnalista)))
                .isInstanceOf(AccesoDenegadoException.class);
    }

    @Test
    void analistaVeSuPropioRequerimientoConPosicionEnCola() {
        when(colaService.calcularActual()).thenReturn(Map.of(10L, new ColaService.PosicionCola(2, 7)));

        var detalle = servicio.detalle(10L, Fixtures.actor(analista));

        assertThat(detalle.codigo()).isEqualTo("RQ-10");
        assertThat(detalle.posicionCola()).isEqualTo(2);
        assertThat(detalle.totalCola()).isEqualTo(7);
    }
}
