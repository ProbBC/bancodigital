package com.bancodigital.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String NOME_ESQUEMA = "bearer-jwt";

    @Bean
    public OpenAPI bancoDigitalOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Banco Digital")
                        .description("API REST para gestão de contas e transferências de um banco digital")
                        .version("v1"))
                .components(new Components().addSecuritySchemes(NOME_ESQUEMA,
                        new SecurityScheme()
                                .name(NOME_ESQUEMA)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Informe o token obtido em POST /auth/login")));
    }
}
