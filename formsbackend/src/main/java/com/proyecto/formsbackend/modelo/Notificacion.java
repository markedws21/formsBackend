package com.proyecto.formsbackend.modelo;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notificacion")
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requerimiento_id")
    private Requerimiento requerimiento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CanalNotificacion canal;

    @Column(nullable = false, length = 200)
    private String asunto;

    @Column(nullable = false, length = 1000)
    private String mensaje;

    @Column(nullable = false)
    private boolean leida;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_envio", nullable = false, length = 20)
    private EstadoEnvio estadoEnvio;

    @Column(nullable = false)
    private int intentos;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_envio")
    private LocalDateTime fechaEnvio;

    protected Notificacion() {
    }

    public Notificacion(Usuario usuario, Requerimiento requerimiento, CanalNotificacion canal,
                        String asunto, String mensaje) {
        this.usuario = usuario;
        this.requerimiento = requerimiento;
        this.canal = canal;
        this.asunto = asunto;
        this.mensaje = mensaje;
        this.estadoEnvio = canal == CanalNotificacion.EMAIL ? EstadoEnvio.PENDIENTE : EstadoEnvio.NO_APLICA;
    }

    @PrePersist
    void alCrear() {
        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }
    }

    public void marcarEnviada() {
        intentos++;
        estadoEnvio = EstadoEnvio.ENVIADO;
        fechaEnvio = LocalDateTime.now();
    }

    public void marcarFallida() {
        intentos++;
        estadoEnvio = EstadoEnvio.FALLIDO;
    }

    public void marcarLeida() {
        leida = true;
    }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public Requerimiento getRequerimiento() { return requerimiento; }
    public CanalNotificacion getCanal() { return canal; }
    public String getAsunto() { return asunto; }
    public String getMensaje() { return mensaje; }
    public boolean isLeida() { return leida; }
    public EstadoEnvio getEstadoEnvio() { return estadoEnvio; }
    public int getIntentos() { return intentos; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public LocalDateTime getFechaEnvio() { return fechaEnvio; }
}
