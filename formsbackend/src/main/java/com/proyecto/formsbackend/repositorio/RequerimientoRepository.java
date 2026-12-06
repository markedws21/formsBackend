package com.proyecto.formsbackend.repositorio;

import com.proyecto.formsbackend.modelo.EstadoRequerimiento;
import com.proyecto.formsbackend.modelo.Requerimiento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;

public interface RequerimientoRepository extends JpaRepository<Requerimiento, Long>,
        JpaSpecificationExecutor<Requerimiento> {

    // Las relaciones que se muestran en los listados se cargan en la misma consulta (evita N+1).
    @Override
    @EntityGraph(attributePaths = {"pais", "direccion", "gerenteIc", "cuenta", "canal", "solicitante", "responsable"})
    Page<Requerimiento> findAll(Specification<Requerimiento> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"pais", "direccion", "gerenteIc", "cuenta", "canal", "solicitante", "responsable"})
    List<Requerimiento> findAll(Specification<Requerimiento> spec, Sort sort);

    List<Requerimiento> findByEstado(EstadoRequerimiento estado);
}
