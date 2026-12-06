package com.proyecto.formsbackend.servicio;

import com.proyecto.formsbackend.config.AppProperties;
import com.proyecto.formsbackend.excepcion.ArchivoDemasiadoGrandeException;
import com.proyecto.formsbackend.excepcion.ArchivoInvalidoException;
import com.proyecto.formsbackend.repositorio.AdjuntoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

/** Validación de adjuntos (HU04 CA2). */
class AdjuntoServiceTest {

    private final AppProperties propiedades = new AppProperties(null,
            new AppProperties.Archivos("target/test-adjuntos", 100, List.of("pdf", "png")), null, null);
    private final AdjuntoService servicio = new AdjuntoService(mock(AdjuntoRepository.class),
            mock(AlmacenamientoService.class), propiedades);

    @Test
    void aceptaExtensionPermitidaSinImportarMayusculas() {
        var archivo = new MockMultipartFile("archivos", "Detalle.PDF", "application/pdf", new byte[10]);

        assertThatCode(() -> servicio.validar(List.of(archivo))).doesNotThrowAnyException();
    }

    @Test
    void rechazaExtensionNoPermitida() {
        var archivo = new MockMultipartFile("archivos", "script.exe", "application/octet-stream", new byte[10]);

        assertThatThrownBy(() -> servicio.validar(List.of(archivo)))
                .isInstanceOf(ArchivoInvalidoException.class)
                .hasMessageContaining("extensión no permitida");
    }

    @Test
    void rechazaArchivoDemasiadoGrande() {
        var archivo = new MockMultipartFile("archivos", "grande.pdf", "application/pdf", new byte[101]);

        assertThatThrownBy(() -> servicio.validar(List.of(archivo)))
                .isInstanceOf(ArchivoDemasiadoGrandeException.class);
    }

    @Test
    void ignoraPartesVaciasYListaNula() {
        var vacio = new MockMultipartFile("archivos", "", "application/octet-stream", new byte[0]);

        assertThatCode(() -> servicio.validar(List.of(vacio))).doesNotThrowAnyException();
        assertThatCode(() -> servicio.validar(null)).doesNotThrowAnyException();
    }
}
