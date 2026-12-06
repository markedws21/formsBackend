package com.proyecto.formsbackend.modelo;

import java.util.Arrays;
import java.util.Optional;
import java.util.function.Function;

/** Catálogos administrables y su nombre en la ruta /api/catalogos/{tipo} (HU15). */
public enum TipoCatalogo {
    PAISES("paises", "país", Pais::new),
    DIRECCIONES("direcciones", "dirección", Direccion::new),
    GERENTES("gerentes", "gerente IC", GerenteIc::new),
    CUENTAS("cuentas", "cuenta", Cuenta::new),
    CANALES("canales", "canal", Canal::new);

    private final String ruta;
    private final String etiqueta;
    private final Function<String, Catalogo> fabrica;

    TipoCatalogo(String ruta, String etiqueta, Function<String, Catalogo> fabrica) {
        this.ruta = ruta;
        this.etiqueta = etiqueta;
        this.fabrica = fabrica;
    }

    public static Optional<TipoCatalogo> desdeRuta(String ruta) {
        return Arrays.stream(values()).filter(t -> t.ruta.equalsIgnoreCase(ruta)).findFirst();
    }

    public Catalogo nuevo(String nombre) {
        return fabrica.apply(nombre);
    }

    public String getRuta() { return ruta; }
    public String getEtiqueta() { return etiqueta; }
}
