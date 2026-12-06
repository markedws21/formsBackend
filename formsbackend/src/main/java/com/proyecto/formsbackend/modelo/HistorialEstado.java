package com.proyecto.formsbackend.modelo;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "historial_estado")
public class HistorialEstado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requerimiento_id", nullable = false)
    private Requerimiento requerimiento;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_anterior", length = 20)
    private EstadoRequerimiento estadoAnterior;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_nuevo", nullable = false, length = 20)
    private EstadoRequerimiento estadoNuevo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(length = 500)
    private String observacion;

    @Column(name = "fecha_cambio", nullable = false)
    private LocalDateTime fechaCambio;

    protected HistorialEstado() {
    }

    public HistorialEstado(Requerimiento requerimiento, EstadoRequerimiento estadoAnterior,
                           EstadoRequerimiento estadoNuevo, Usuario usuario, String observacion) {
        this.requerimiento = requerimiento;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.usuario = usuario;
        this.observacion = observacion;
    }

    @PrePersist
    void alCrear() {
        if (fechaCambio == null) {
            fechaCambio = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public Requerimiento getRequerimiento() { return requerimiento; }
    public EstadoRequerimiento getEstadoAnterior() { return estadoAnterior; }
    public EstadoRequerimiento getEstadoNuevo() { return estadoNuevo; }
    public Usuario getUsuario() { return usuario; }
    public String getObservacion() { return observacion; }
    public LocalDateTime getFechaCambio() { return fechaCambio; }
}
