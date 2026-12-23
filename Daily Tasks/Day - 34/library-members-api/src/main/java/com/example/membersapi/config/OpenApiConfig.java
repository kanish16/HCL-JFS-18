package com.example.membersapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI membersApiOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Library Members API")
                        .version("v1")
                        .description("REST API for managing library members"))
                .servers(List.of(new Server().url("http://localhost:8080")));
    }
}
