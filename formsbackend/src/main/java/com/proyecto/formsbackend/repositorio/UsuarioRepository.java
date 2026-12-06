package com.proyecto.formsbackend.repositorio;

import com.proyecto.formsbackend.modelo.RolNombre;
import com.proyecto.formsbackend.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    List<Usuario> findAllByOrderByNombresAscApellidosAsc();

    List<Usuario> findByRolNombreOrderByNombresAscApellidosAsc(RolNombre rol);
}
