package com.proyecto.formsbackend.modelo;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "cuenta")
public class Cuenta extends Catalogo {

    protected Cuenta() {
    }

    public Cuenta(String nombre) {
        super(nombre);
    }
}
