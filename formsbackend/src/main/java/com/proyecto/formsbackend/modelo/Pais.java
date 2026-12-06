package com.proyecto.formsbackend.modelo;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "pais")
public class Pais extends Catalogo {

    protected Pais() {
    }

    public Pais(String nombre) {
        super(nombre);
    }
}
