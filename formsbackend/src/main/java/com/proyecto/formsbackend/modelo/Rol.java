package com.proyecto.formsbackend.modelo;

import jakarta.persistence.*;

@Entity
@Table(name = "rol")
public class Rol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true, length = 30)
    private RolNombre nombre;

    protected Rol() {
    }

    public Rol(RolNombre nombre) {
        this.nombre = nombre;
    }

    public Integer getId() { return id; }
    public RolNombre getNombre() { return nombre; }
}
