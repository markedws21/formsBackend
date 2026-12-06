package com.proyecto.formsbackend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** Verifica que la aplicación arranca y que las migraciones Flyway se aplican sobre H2. */
@SpringBootTest
@ActiveProfiles("test")
class FormsbackendApplicationTests {

    @Test
    void contextLoads() {
    }

}
