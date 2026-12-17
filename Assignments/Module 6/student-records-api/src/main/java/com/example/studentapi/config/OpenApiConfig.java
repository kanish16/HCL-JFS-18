package com.example.studentapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI studentRecordsOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Student Records Management REST API")
                        .version("v1.0.0")
                        .description("REST API for creating, viewing, updating, and managing student records.")
                        .contact(new Contact()
                                .name("Student Records API Support")
                                .email("support@example.com")
                                .url("http://localhost:8080")))
                .servers(List.of(new Server()
                        .url("http://localhost:8081")
                        .description("Local development server")));
    }
}
