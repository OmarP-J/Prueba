package com.oriontek.clientes.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI oriontekOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("OrionTek - API de Control de Clientes y Direcciones")
                        .description("API REST desarrollada con Spring Boot, arquitectura CQRS y PostgreSQL para gestionar clientes y sus N direcciones asociadas.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Jaroly Omar Polanco Jiménez")
                                .email("j.omar.polanco.j@gmail.com")));
    }
}
