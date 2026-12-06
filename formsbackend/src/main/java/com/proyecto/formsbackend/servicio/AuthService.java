package com.proyecto.formsbackend.servicio;

import com.proyecto.formsbackend.api.dto.LoginRequest;
import com.proyecto.formsbackend.api.dto.LoginResponse;
import com.proyecto.formsbackend.api.dto.UsuarioResponse;
import com.proyecto.formsbackend.excepcion.CredencialesInvalidasException;
import com.proyecto.formsbackend.modelo.Usuario;
import com.proyecto.formsbackend.repositorio.UsuarioRepository;
import com.proyecto.formsbackend.seguridad.JwtService;
import com.proyecto.formsbackend.seguridad.UsuarioAutenticado;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

/** Inicio de sesión con correo y contraseña (HU01). */
@Service
public class AuthService {

    static final String MENSAJE_CREDENCIALES = "Usuario o contraseña incorrectos.";
    static final String MENSAJE_DESACTIVADO = "El usuario está desactivado. Comuníquese con el coordinador.";

    /** Hash de relleno para que un correo inexistente tarde lo mismo que una contraseña errónea. */
    private static final String HASH_RELLENO = "$2a$10$VW8GCpY8/PtzRRtBHIGV6OYtxBo.N8nsxmiStBHyS8AmC.l8nmtHK";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        Optional<Usuario> encontrado = usuarioRepository.findByEmailIgnoreCase(request.email().trim());
        String hash = encontrado.map(Usuario::getPasswordHash).orElse(HASH_RELLENO);
        boolean coincide = passwordEncoder.matches(request.password(), hash);
        if (encontrado.isEmpty() || !coincide) {
            throw new CredencialesInvalidasException(MENSAJE_CREDENCIALES);
        }
        Usuario usuario = encontrado.get();
        // Solo se informa la desactivación a quien conoce la contraseña.
        if (!usuario.isActivo()) {
            throw new CredencialesInvalidasException(MENSAJE_DESACTIVADO);
        }
        JwtService.TokenGenerado token = jwtService.generar(UsuarioAutenticado.desde(usuario));
        return new LoginResponse(token.token(), "Bearer", token.expiraEn(), UsuarioResponse.desdeEntidad(usuario));
    }
}
