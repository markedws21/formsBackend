package com.proyecto.formsbackend.modelo;

import jakarta.persistence.*;

/** Metadatos del archivo; el contenido se guarda en el almacén de archivos (disco/volumen). */
@Entity
@Table(name = "adjunto")
public class Adjunto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requerimiento_id", nullable = false)
    private Requerimiento requerimiento;

    @Column(name = "nombre_archivo", nullable = false, length = 255)
    private String nombreArchivo;

    /** Ruta relativa dentro del directorio de adjuntos. */
    @Column(nullable = false, length = 500)
    private String ruta;

    @Column(name = "tipo_mime", length = 150)
    private String tipoMime;

    @Column(name = "tamano_bytes", nullable = false)
    private Long tamanoBytes;

    protected Adjunto() {
    }

    public Adjunto(Requerimiento requerimiento, String nombreArchivo, String ruta,
                   String tipoMime, Long tamanoBytes) {
        this.requerimiento = requerimiento;
        this.nombreArchivo = nombreArchivo;
        this.ruta = ruta;
        this.tipoMime = tipoMime;
        this.tamanoBytes = tamanoBytes;
    }

    public Long getId() { return id; }
    public Requerimiento getRequerimiento() { return requerimiento; }
    public String getNombreArchivo() { return nombreArchivo; }
    public String getRuta() { return ruta; }
    public String getTipoMime() { return tipoMime; }
    public Long getTamanoBytes() { return tamanoBytes; }
}
