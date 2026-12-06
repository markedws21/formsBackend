package com.proyecto.formsbackend.modelo;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "comentario")
public class Comentario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requerimiento_id", nullable = false)
    private Requerimiento requerimiento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, columnDefinition = "text")
    private String contenido;

    @Column(nullable = false)
    private LocalDateTime fecha;

    protected Comentario() {
    }

    public Comentario(Requerimiento requerimiento, Usuario usuario, String contenido) {
        this.requerimiento = requerimiento;
        this.usuario = usuario;
        this.contenido = contenido;
    }

    @PrePersist
    void alCrear() {
        if (fecha == null) {
            fecha = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public Requerimiento getRequerimiento() { return requerimiento; }
    public Usuario getUsuario() { return usuario; }
    public String getContenido() { return contenido; }
    public LocalDateTime getFecha() { return fecha; }
}
