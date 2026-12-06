package com.proyecto.formsbackend.repositorio;

import com.proyecto.formsbackend.modelo.Comentario;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ComentarioRepository extends JpaRepository<Comentario, Long> {

    @EntityGraph(attributePaths = "usuario")
    List<Comentario> findByRequerimientoIdOrderByFechaAscIdAsc(Long requerimientoId);
}
