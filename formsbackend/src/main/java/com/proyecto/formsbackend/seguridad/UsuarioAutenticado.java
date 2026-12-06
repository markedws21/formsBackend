package com.proyecto.formsbackend.seguridad;

import com.proyecto.formsbackend.modelo.RolNombre;
import com.proyecto.formsbackend.modelo.Usuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.List;

/** Usuario de la sesión actual; se obtiene en los controladores con {@code @AuthenticationPrincipal}. */
public record UsuarioAutenticado(
        Long id,
        String email,
        String passwordHash,
        String nombreCompleto,
        RolNombre rol,
        boolean activo
) implements UserDetails {

    public static UsuarioAutenticado desde(Usuario usuario) {
        return new UsuarioAutenticado(usuario.getId(), usuario.getEmail(), usuario.getPasswordHash(),
                usuario.getNombreCompleto(), usuario.getRol().getNombre(), usuario.isActivo());
    }

    public boolean esAnalista() {
        return rol == RolNombre.ANALISTA;
    }

    public boolean esCoordinador() {
        return rol == RolNombre.COORDINADOR;
    }

    public boolean esDesarrollador() {
        return rol == RolNombre.DESARROLLADOR;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isEnabled() {
        return activo;
    }
}
