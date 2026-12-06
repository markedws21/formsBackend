package com.proyecto.formsbackend.modelo;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "requerimiento")
public class Requerimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoRequerimiento tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Plataforma plataforma;

    @Column(nullable = false, columnDefinition = "text")
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pais_id", nullable = false)
    private Pais pais;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "direccion_id", nullable = false)
    private Direccion direccion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "gerente_ic_id", nullable = false)
    private GerenteIc gerenteIc;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cuenta_id", nullable = false)
    private Cuenta cuenta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "canal_id", nullable = false)
    private Canal canal;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "solicitante_id", nullable = false)
    private Usuario solicitante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_id")
    private Usuario responsable;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoRequerimiento estado = EstadoRequerimiento.PENDIENTE;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private Prioridad prioridad;

    @Column(name = "dias_desarrollo")
    private Integer diasDesarrollo;

    @Column(name = "fecha_inicio")
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDate fechaFin;

    @Column(name = "copia_correo", nullable = false)
    private boolean copiaCorreo;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    protected Requerimiento() {
    }

    public Requerimiento(String codigo, TipoRequerimiento tipo, Plataforma plataforma, String descripcion,
                         Pais pais, Direccion direccion, GerenteIc gerenteIc, Cuenta cuenta, Canal canal,
                         Usuario solicitante, boolean copiaCorreo) {
        this.codigo = codigo;
        this.tipo = tipo;
        this.plataforma = plataforma;
        this.descripcion = descripcion;
        this.pais = pais;
        this.direccion = direccion;
        this.gerenteIc = gerenteIc;
        this.cuenta = cuenta;
        this.canal = canal;
        this.solicitante = solicitante;
        this.copiaCorreo = copiaCorreo;
    }

    @PrePersist
    void alCrear() {
        LocalDateTime ahora = LocalDateTime.now();
        if (fechaRegistro == null) {
            fechaRegistro = ahora;
        }
        fechaActualizacion = ahora;
    }

    @PreUpdate
    void alActualizar() {
        fechaActualizacion = LocalDateTime.now();
    }

    /** Registra la planificación del coordinador (HU10). */
    public void planificar(Usuario responsable, Prioridad prioridad, Integer diasDesarrollo,
                           LocalDate fechaInicio, LocalDate fechaFin) {
        this.responsable = responsable;
        this.prioridad = prioridad;
        this.diasDesarrollo = diasDesarrollo;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    public boolean esSolicitante(Long usuarioId) {
        return solicitante != null && solicitante.getId().equals(usuarioId);
    }

    public boolean esResponsable(Long usuarioId) {
        return responsable != null && responsable.getId().equals(usuarioId);
    }

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public TipoRequerimiento getTipo() { return tipo; }
    public Plataforma getPlataforma() { return plataforma; }
    public String getDescripcion() { return descripcion; }
    public Pais getPais() { return pais; }
    public Direccion getDireccion() { return direccion; }
    public GerenteIc getGerenteIc() { return gerenteIc; }
    public Cuenta getCuenta() { return cuenta; }
    public Canal getCanal() { return canal; }
    public Usuario getSolicitante() { return solicitante; }
    public Usuario getResponsable() { return responsable; }
    public EstadoRequerimiento getEstado() { return estado; }
    public void setEstado(EstadoRequerimiento estado) { this.estado = estado; }
    public Prioridad getPrioridad() { return prioridad; }
    public Integer getDiasDesarrollo() { return diasDesarrollo; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public boolean isCopiaCorreo() { return copiaCorreo; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
}
