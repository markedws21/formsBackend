package com.proyecto.formsbackend.modelo;

import jakarta.persistence.*;

/**
 * Base común de los catálogos del formulario (país, dirección, gerente IC, cuenta y canal).
 * Un elemento desactivado deja de ofrecerse en el formulario, pero se conserva en los RQ históricos.
 */
@MappedSuperclass
public abstract class Catalogo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(nullable = false)
    private boolean activo = true;

    protected Catalogo() {
    }

    protected Catalogo(String nombre) {
        this.nombre = nombre;
    }

    public Integer getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
