package com.vodafone.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// General information shown at the top of the Swagger UI page
// Swagger UI:   http://localhost:8080/swagger-ui.html
// OpenAPI JSON: http://localhost:8080/v3/api-docs
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI productApiOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Product API")
                        .description("REST API to create, read, update and delete products")
                        .version("1.0.0")
                        .contact(new Contact().name("Vodafone Training")));
    }

}
