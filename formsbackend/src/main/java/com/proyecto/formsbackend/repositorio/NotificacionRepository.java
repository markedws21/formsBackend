package com.proyecto.formsbackend.repositorio;

import com.proyecto.formsbackend.modelo.CanalNotificacion;
import com.proyecto.formsbackend.modelo.EstadoEnvio;
import com.proyecto.formsbackend.modelo.Notificacion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {

    @EntityGraph(attributePaths = "requerimiento")
    List<Notificacion> findByUsuarioIdAndCanalOrderByFechaCreacionDescIdDesc(Long usuarioId,
                                                                              CanalNotificacion canal);

    @EntityGraph(attributePaths = "requerimiento")
    List<Notificacion> findByUsuarioIdAndCanalAndLeidaFalseOrderByFechaCreacionDescIdDesc(
            Long usuarioId, CanalNotificacion canal);

    long countByUsuarioIdAndCanalAndLeidaFalse(Long usuarioId, CanalNotificacion canal);

    Optional<Notificacion> findByIdAndUsuarioId(Long id, Long usuarioId);

    /** Correos pendientes o fallidos que aún pueden reintentarse. */
    List<Notificacion> findByCanalAndEstadoEnvioInAndIntentosLessThanAndFechaCreacionBefore(
            CanalNotificacion canal, Collection<EstadoEnvio> estados, int maxIntentos, LocalDateTime antesDe);
}
