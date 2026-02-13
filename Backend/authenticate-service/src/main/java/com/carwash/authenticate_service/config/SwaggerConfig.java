package com.carwash.authenticate_service.config;


import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI washerOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Authenticate Service API")
                        .description("Operations Related to Authentication")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("i-Transform Dev Team")
                                .email("support@itransform.com")
                                .url("https://itransform.com")
                        )
                )
                .servers(List.of(
                        new Server().url("http://localhost:8082").description("Generated server url")
                ));
    }

    @Bean
    public GroupedOpenApi adminApiGroup() {
        return GroupedOpenApi.builder()
                .group("ADMIN")
                .pathsToMatch("/api/v1/admin/**")
                .build();
    }

    @Bean
    public GroupedOpenApi customerApiGroup() {
        return GroupedOpenApi.builder()
                .group("CUSTOMER")
                .pathsToMatch("/api/v1/customer/**")
                .build();
    }

    @Bean
    public GroupedOpenApi washerApiGroup() {
        return GroupedOpenApi.builder()
                .group("Washer")
                .pathsToMatch("/api/v1/washer/**")
                .build();
    }

    @Bean
    public GroupedOpenApi authenticateApiGroup() {
        return GroupedOpenApi.builder()
                .group("Authenticate")
                .pathsToMatch("/api/v1/auth/**")
                .build();
    }
}
