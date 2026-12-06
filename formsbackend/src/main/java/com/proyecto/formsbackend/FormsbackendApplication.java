package com.proyecto.formsbackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class FormsbackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(FormsbackendApplication.class, args);
    }

}
