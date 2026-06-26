package com.example.bookcatalog.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI bookCatalogOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Book Catalog Service API")
                        .description("CRUD and search API for a personal library catalog.")
                        .version("0.0.1")
                        .contact(new Contact().name("Book Catalog Team"))
                        .license(new License().name("MIT")));
    }
}
