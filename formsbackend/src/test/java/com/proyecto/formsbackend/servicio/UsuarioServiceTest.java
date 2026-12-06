package com.proyecto.formsbackend.servicio;

import com.proyecto.formsbackend.api.dto.UsuarioRequest;
import com.proyecto.formsbackend.excepcion.DatosInvalidosException;
import com.proyecto.formsbackend.excepcion.ReglaNegocioException;
import com.proyecto.formsbackend.modelo.Rol;
import com.proyecto.formsbackend.modelo.RolNombre;
import com.proyecto.formsbackend.modelo.Usuario;
import com.proyecto.formsbackend.repositorio.RolRepository;
import com.proyecto.formsbackend.repositorio.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Gestión de usuarios (HU02, CP03). */
@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock private UsuarioRepository usuarioRepository;
    @Mock private RolRepository rolRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @InjectMocks private UsuarioService servicio;

    private UsuarioRequest request(String email, String password) {
        return new UsuarioRequest("María", "Torres", email, password, RolNombre.ANALISTA);
    }

    @Test
    void crearRechazaCorreoDuplicado() {
        when(usuarioRepository.existsByEmailIgnoreCase("ana@luckyrq.test")).thenReturn(true);

        assertThatThrownBy(() -> servicio.crear(request(" Ana@LuckyRQ.test ", "Clave12345")))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("ana@luckyrq.test");
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void crearExigeContrasena() {
        assertThatThrownBy(() -> servicio.crear(request("nuevo@luckyrq.test", null)))
                .isInstanceOf(DatosInvalidosException.class);
    }

    @Test
    void crearGuardaCorreoNormalizadoYContrasenaCifrada() {
        when(rolRepository.findByNombre(RolNombre.ANALISTA)).thenReturn(Optional.of(new Rol(RolNombre.ANALISTA)));
        when(passwordEncoder.encode("Clave12345")).thenReturn("HASH");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        var creado = servicio.crear(request("Nuevo@LuckyRQ.test", "Clave12345"));

        assertThat(creado.email()).isEqualTo("nuevo@luckyrq.test");
        assertThat(creado.rol()).isEqualTo(RolNombre.ANALISTA);
        assertThat(creado.activo()).isTrue();
    }

    @Test
    void actualizarConservaLaContrasenaSiNoSeEnvia() {
        Usuario coordinador = Fixtures.usuario(2, RolNombre.COORDINADOR);
        Usuario analista = Fixtures.usuario(5, RolNombre.ANALISTA);
        when(usuarioRepository.findById(5L)).thenReturn(Optional.of(analista));
        when(usuarioRepository.existsByEmailIgnoreCaseAndIdNot("nuevo@luckyrq.test", 5L)).thenReturn(false);
        when(rolRepository.findByNombre(RolNombre.DESARROLLADOR)).thenReturn(Optional.of(new Rol(RolNombre.DESARROLLADOR)));
        when(usuarioRepository.save(analista)).thenReturn(analista);

        var actualizado = servicio.actualizar(5L, new UsuarioRequest("Ana", "Pérez", "Nuevo@luckyrq.test", "",
                RolNombre.DESARROLLADOR), Fixtures.actor(coordinador));

        assertThat(actualizado.rol()).isEqualTo(RolNombre.DESARROLLADOR);
        assertThat(actualizado.email()).isEqualTo("nuevo@luckyrq.test");
        assertThat(analista.getPasswordHash()).isEqualTo("hash");
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void actualizarCambiaLaContrasenaSiSeEnvia() {
        Usuario coordinador = Fixtures.usuario(2, RolNombre.COORDINADOR);
        Usuario analista = Fixtures.usuario(5, RolNombre.ANALISTA);
        when(usuarioRepository.findById(5L)).thenReturn(Optional.of(analista));
        when(rolRepository.findByNombre(RolNombre.ANALISTA)).thenReturn(Optional.of(new Rol(RolNombre.ANALISTA)));
        when(passwordEncoder.encode("NuevaClave1")).thenReturn("NUEVO_HASH");
        when(usuarioRepository.save(analista)).thenReturn(analista);

        servicio.actualizar(5L, request("u5@luckyrq.test", "NuevaClave1"), Fixtures.actor(coordinador));

        assertThat(analista.getPasswordHash()).isEqualTo("NUEVO_HASH");
    }

    @Test
    void actualizarRechazaCorreoDeOtroUsuario() {
        Usuario coordinador = Fixtures.usuario(2, RolNombre.COORDINADOR);
        when(usuarioRepository.findById(5L)).thenReturn(Optional.of(Fixtures.usuario(5, RolNombre.ANALISTA)));
        when(usuarioRepository.existsByEmailIgnoreCaseAndIdNot("otro@luckyrq.test", 5L)).thenReturn(true);

        assertThatThrownBy(() -> servicio.actualizar(5L, request("otro@luckyrq.test", null), Fixtures.actor(coordinador)))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void coordinadorNoPuedeQuitarseSuPropioRol() {
        Usuario coordinador = Fixtures.usuario(2, RolNombre.COORDINADOR);
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(coordinador));

        assertThatThrownBy(() -> servicio.actualizar(2L, request("u2@luckyrq.test", null), Fixtures.actor(coordinador)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("rol de coordinador");
    }

    @Test
    void buscarUsuarioInexistenteDevuelve404() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.buscarPorId(99L))
                .isInstanceOf(com.proyecto.formsbackend.excepcion.RecursoNoEncontradoException.class);
    }

    @Test
    void coordinadorNoPuedeDesactivarseASiMismo() {
        Usuario coordinador = Fixtures.usuario(2, RolNombre.COORDINADOR);
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(coordinador));

        assertThatThrownBy(() -> servicio.cambiarActivo(2L, false, Fixtures.actor(coordinador)))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void desactivarOtroUsuario() {
        Usuario coordinador = Fixtures.usuario(2, RolNombre.COORDINADOR);
        Usuario analista = Fixtures.usuario(5, RolNombre.ANALISTA);
        when(usuarioRepository.findById(5L)).thenReturn(Optional.of(analista));
        when(usuarioRepository.save(analista)).thenReturn(analista);

        assertThat(servicio.cambiarActivo(5L, false, Fixtures.actor(coordinador)).activo()).isFalse();
    }
}
