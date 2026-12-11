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
                        .title("OrionTek - API de Clientes y Direcciones")
                        .description("API REST para el control de clientes y sus direcciones.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Jaroly Omar Polanco")
                                .email("jopjimenez21@gmail.com")));
    }
}
