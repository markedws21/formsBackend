package com.proyecto.formsbackend.repositorio;

import com.proyecto.formsbackend.modelo.Correlativo;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface CorrelativoRepository extends JpaRepository<Correlativo, String> {

    /** Bloquea la fila (SELECT ... FOR UPDATE) para que dos registros simultáneos no repitan código. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Correlativo c where c.tipo = :tipo")
    Optional<Correlativo> bloquearPorTipo(@Param("tipo") String tipo);
}
