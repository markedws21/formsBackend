package com.proyecto.formsbackend.modelo;

import jakarta.persistence.*;

/** Último número usado por tipo de requerimiento; se bloquea al generar un código nuevo. */
@Entity
@Table(name = "correlativo")
public class Correlativo {

    @Id
    @Column(length = 20)
    private String tipo;

    @Column(nullable = false)
    private Integer ultimo;

    protected Correlativo() {
    }

    public Correlativo(String tipo, Integer ultimo) {
        this.tipo = tipo;
        this.ultimo = ultimo;
    }

    /** Incrementa el contador y devuelve el nuevo número. */
    public int siguiente() {
        ultimo = ultimo + 1;
        return ultimo;
    }

    public String getTipo() { return tipo; }
    public Integer getUltimo() { return ultimo; }
}
