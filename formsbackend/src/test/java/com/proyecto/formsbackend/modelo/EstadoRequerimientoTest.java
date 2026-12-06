package com.proyecto.formsbackend.modelo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

/** Máquina de estados (HU11, CP11). */
class EstadoRequerimientoTest {

    @ParameterizedTest
    @CsvSource({
            "PENDIENTE, EN_PROCESO",
            "PENDIENTE, CANCELADO",
            "EN_PROCESO, VALIDACION",
            "EN_PROCESO, CANCELADO",
            "VALIDACION, TERMINADO",
            "VALIDACION, EN_PROCESO",
            "VALIDACION, CANCELADO"
    })
    void permiteTransicionesValidas(EstadoRequerimiento origen, EstadoRequerimiento destino) {
        assertThat(origen.puedeCambiarA(destino)).isTrue();
    }

    @ParameterizedTest
    @CsvSource({
            "PENDIENTE, VALIDACION",
            "PENDIENTE, TERMINADO",
            "EN_PROCESO, TERMINADO",
            "EN_PROCESO, PENDIENTE",
            "TERMINADO, EN_PROCESO",
            "CANCELADO, PENDIENTE"
    })
    void rechazaTransicionesInvalidas(EstadoRequerimiento origen, EstadoRequerimiento destino) {
        assertThat(origen.puedeCambiarA(destino)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(value = EstadoRequerimiento.class, names = {"TERMINADO", "CANCELADO"})
    void estadosFinalesNoTienenSalida(EstadoRequerimiento estado) {
        assertThat(estado.esFinal()).isTrue();
        assertThat(estado.siguientesPermitidos()).isEmpty();
    }

    @Test
    void estadosIntermediosNoSonFinales() {
        assertThat(EstadoRequerimiento.PENDIENTE.esFinal()).isFalse();
        assertThat(EstadoRequerimiento.EN_PROCESO.esFinal()).isFalse();
        assertThat(EstadoRequerimiento.VALIDACION.esFinal()).isFalse();
    }
}
