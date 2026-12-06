package com.proyecto.formsbackend.repositorio;

import com.proyecto.formsbackend.modelo.Catalogo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;
import java.util.List;

/** Operaciones comunes de los cinco catálogos del formulario. */
@NoRepositoryBean
public interface CatalogoRepository<T extends Catalogo> extends JpaRepository<T, Integer> {

    List<T> findAllByOrderByNombreAsc();

    List<T> findByActivoTrueOrderByNombreAsc();

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Integer id);
}
