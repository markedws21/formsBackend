package com.proyecto.formsbackend.modelo;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "direccion")
public class Direccion extends Catalogo {

    protected Direccion() {
    }

    public Direccion(String nombre) {
        super(nombre);
    }
}
