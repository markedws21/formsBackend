package com.proyecto.formsbackend.repositorio;

import com.proyecto.formsbackend.modelo.Adjunto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AdjuntoRepository extends JpaRepository<Adjunto, Long> {

    List<Adjunto> findByRequerimientoIdOrderByIdAsc(Long requerimientoId);

    Optional<Adjunto> findByIdAndRequerimientoId(Long id, Long requerimientoId);
}
