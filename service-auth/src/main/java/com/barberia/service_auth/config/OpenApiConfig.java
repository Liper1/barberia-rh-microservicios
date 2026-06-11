package com.barberia.service_auth.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

@Configuration
public class OpenApiConfig
{
    @Bean
    public OpenAPI customOpenAPI()
    {
        return new OpenAPI()
                .info(new Info()
                        .title("API Barbería - Servicio de Autenticación")
                        .version("1.0")
                        .description("Documentación del Sistema de Agenda Barbería - Autenticación por token JWT"))
                .servers(List.of(
                        new Server().url("http://localhost:9090").description("API Gateway"),
                        new Server().url("http://localhost:8091").description("Directo")
                ));
    }
}
