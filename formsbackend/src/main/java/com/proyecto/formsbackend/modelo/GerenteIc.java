package com.proyecto.formsbackend.modelo;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "gerente_ic")
public class GerenteIc extends Catalogo {

    protected GerenteIc() {
    }

    public GerenteIc(String nombre) {
        super(nombre);
    }
}
