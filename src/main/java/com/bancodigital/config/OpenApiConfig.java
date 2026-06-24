package com.bancodigital.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI bancoDigitalOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("API Banco Digital")
                .description("API REST para gestão de contas e transferências de um banco digital")
                .version("v1"));
    }
}
