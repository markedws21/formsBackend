package com.proyecto.formsbackend.repositorio;

import com.proyecto.formsbackend.modelo.Requerimiento;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import java.util.ArrayList;
import java.util.List;

public final class RequerimientoSpecs {

    private RequerimientoSpecs() {
    }

    public static Specification<Requerimiento> filtrar(FiltroRequerimiento f) {
        return (root, query, cb) -> {
            List<Predicate> condiciones = new ArrayList<>();
            if (f.estado() != null) {
                condiciones.add(cb.equal(root.get("estado"), f.estado()));
            }
            if (f.tipo() != null) {
                condiciones.add(cb.equal(root.get("tipo"), f.tipo()));
            }
            if (f.plataforma() != null) {
                condiciones.add(cb.equal(root.get("plataforma"), f.plataforma()));
            }
            if (f.paisId() != null) {
                condiciones.add(cb.equal(root.get("pais").get("id"), f.paisId()));
            }
            if (f.responsableId() != null) {
                condiciones.add(cb.equal(root.get("responsable").get("id"), f.responsableId()));
            }
            if (f.sinAsignar()) {
                condiciones.add(cb.isNull(root.get("responsable")));
            }
            if (f.solicitanteId() != null) {
                condiciones.add(cb.equal(root.get("solicitante").get("id"), f.solicitanteId()));
            }
            if (f.desde() != null) {
                condiciones.add(cb.greaterThanOrEqualTo(root.get("fechaRegistro"), f.desde().atStartOfDay()));
            }
            if (f.hasta() != null) {
                condiciones.add(cb.lessThan(root.get("fechaRegistro"), f.hasta().plusDays(1).atStartOfDay()));
            }
            if (f.codigo() != null && !f.codigo().isBlank()) {
                condiciones.add(cb.like(cb.upper(root.get("codigo")),
                        "%" + f.codigo().trim().toUpperCase() + "%"));
            }
            return cb.and(condiciones.toArray(new Predicate[0]));
        };
    }
}
