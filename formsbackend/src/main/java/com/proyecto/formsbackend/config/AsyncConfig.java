package com.proyecto.formsbackend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Habilita el envío asíncrono de correos y la tarea periódica de reintentos. */
@Configuration
@EnableAsync
@EnableScheduling
public class AsyncConfig {
}
