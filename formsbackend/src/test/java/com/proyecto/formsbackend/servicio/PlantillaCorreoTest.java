package com.proyecto.formsbackend.servicio;

import org.junit.jupiter.api.Test;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class PlantillaCorreoTest {

    private String procesar(Context contexto) {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        SpringTemplateEngine motor = new SpringTemplateEngine();
        motor.setTemplateResolver(resolver);
        return motor.process("correo/notificacion", contexto);
    }

    @Test
    void muestraLosDatosDelRequerimiento() {
        Context contexto = new Context();
        contexto.setVariable("destinatario", "Mark Analista");
        contexto.setVariable("asunto", "RQ-0001 fue asignado");
        contexto.setVariable("mensaje", "Responsable: Julian Desarrollador.");
        contexto.setVariable("codigo", "RQ-0001");
        contexto.setVariable("estado", "PENDIENTE");
        contexto.setVariable("responsable", "Julian Desarrollador");
        contexto.setVariable("fechaInicio", LocalDate.of(2026, 12, 9));
        contexto.setVariable("fechaFin", LocalDate.of(2026, 12, 12));

        String html = procesar(contexto);

        assertThat(html).contains("Estimado(a) <span>Mark Analista</span>:", "Responsable: Julian Desarrollador.",
                "<td>RQ-0001</td>", "<td>09/12/2026 al 12/12/2026</td>");
    }

    @Test
    void sinRequerimientoNoMuestraElBloqueDeDatos() {
        Context contexto = new Context();
        contexto.setVariable("destinatario", "Mark Analista");
        contexto.setVariable("asunto", "Aviso");
        contexto.setVariable("mensaje", "Mensaje");

        assertThat(procesar(contexto)).doesNotContain("<table");
    }
}
