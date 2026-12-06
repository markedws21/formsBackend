package com.proyecto.formsbackend.repositorio;

import com.proyecto.formsbackend.modelo.Rol;
import com.proyecto.formsbackend.modelo.RolNombre;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RolRepository extends JpaRepository<Rol, Integer> {

    Optional<Rol> findByNombre(RolNombre nombre);
}
