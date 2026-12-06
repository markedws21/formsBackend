package com.proyecto.formsbackend.repositorio;

import com.proyecto.formsbackend.modelo.EstadoRequerimiento;
import com.proyecto.formsbackend.modelo.HistorialEstado;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;

public interface HistorialEstadoRepository extends JpaRepository<HistorialEstado, Long> {

    @EntityGraph(attributePaths = "usuario")
    List<HistorialEstado> findByRequerimientoIdOrderByFechaCambioAscIdAsc(Long requerimientoId);

    @EntityGraph(attributePaths = "requerimiento")
    List<HistorialEstado> findByRequerimientoIdInAndEstadoNuevo(Collection<Long> requerimientoIds,
                                                                 EstadoRequerimiento estadoNuevo);
}
