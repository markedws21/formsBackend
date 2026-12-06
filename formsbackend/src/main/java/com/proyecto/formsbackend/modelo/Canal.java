package com.proyecto.formsbackend.modelo;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "canal")
public class Canal extends Catalogo {

    protected Canal() {
    }

    public Canal(String nombre) {
        super(nombre);
    }
}
