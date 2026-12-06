package com.proyecto.formsbackend.servicio;

import com.proyecto.formsbackend.api.dto.UsuarioRequest;
import com.proyecto.formsbackend.api.dto.UsuarioResponse;
import com.proyecto.formsbackend.excepcion.DatosInvalidosException;
import com.proyecto.formsbackend.excepcion.RecursoNoEncontradoException;
import com.proyecto.formsbackend.excepcion.ReglaNegocioException;
import com.proyecto.formsbackend.modelo.Rol;
import com.proyecto.formsbackend.modelo.RolNombre;
import com.proyecto.formsbackend.modelo.Usuario;
import com.proyecto.formsbackend.repositorio.RolRepository;
import com.proyecto.formsbackend.repositorio.UsuarioRepository;
import com.proyecto.formsbackend.seguridad.UsuarioAutenticado;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/** Gestión de usuarios y roles por el coordinador (HU02). */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, RolRepository rolRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(RolNombre rol) {
        List<Usuario> usuarios = rol == null
                ? usuarioRepository.findAllByOrderByNombresAscApellidosAsc()
                : usuarioRepository.findByRolNombreOrderByNombresAscApellidosAsc(rol);
        return usuarios.stream().map(UsuarioResponse::desdeEntidad).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Long id) {
        return UsuarioResponse.desdeEntidad(obtener(id));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest request) {
        String email = normalizarEmail(request.email());
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new ReglaNegocioException("Ya existe un usuario registrado con el correo " + email + ".");
        }
        if (request.password() == null || request.password().isBlank()) {
            throw new DatosInvalidosException("La contraseña es obligatoria al crear un usuario.");
        }
        Usuario usuario = new Usuario(request.nombres().trim(), request.apellidos().trim(), email,
                passwordEncoder.encode(request.password()), obtenerRol(request.rol()));
        return UsuarioResponse.desdeEntidad(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioRequest request, UsuarioAutenticado actor) {
        Usuario usuario = obtener(id);
        String email = normalizarEmail(request.email());
        if (usuarioRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ReglaNegocioException("Otro usuario ya utiliza el correo " + email + ".");
        }
        if (id.equals(actor.id()) && request.rol() != RolNombre.COORDINADOR) {
            throw new ReglaNegocioException("No puede quitarse a sí mismo el rol de coordinador.");
        }
        usuario.setNombres(request.nombres().trim());
        usuario.setApellidos(request.apellidos().trim());
        usuario.setEmail(email);
        usuario.setRol(obtenerRol(request.rol()));
        if (request.password() != null && !request.password().isBlank()) {
            usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        return UsuarioResponse.desdeEntidad(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse cambiarActivo(Long id, boolean activo, UsuarioAutenticado actor) {
        Usuario usuario = obtener(id);
        if (!activo && id.equals(actor.id())) {
            throw new ReglaNegocioException("No puede desactivar su propio usuario.");
        }
        usuario.setActivo(activo);
        return UsuarioResponse.desdeEntidad(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public Usuario obtener(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un usuario con el ID " + id + "."));
    }

    private Rol obtenerRol(RolNombre nombre) {
        return rolRepository.findByNombre(nombre)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el rol " + nombre + "."));
    }

    private static String normalizarEmail(String email) {
        return email.trim().toLowerCase();
    }
}
