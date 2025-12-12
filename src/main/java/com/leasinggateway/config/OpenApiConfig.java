package com.leasinggateway.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI leasingGatewayOpenAPI() {
        Server server = new Server();
        server.setUrl("http://localhost:8080");
        server.setDescription("Local Development Server");

        Info info = new Info()
                .title("Leasing Gateway API")
                .version("1.0.0")
                .description("""
                    API для интеграции с PrimeCord и управления лизинговыми операциями.
                    
                    ## Основные возможности:
                    - 🔐 Аутентификация через PrimeCord
                    - 🔍 Диагностика подключения
                    - 📊 Управление токенами
                    - 🏢 Управление лизинговыми операциями
                    """);

        return new OpenAPI()
                .info(info)
                .servers(List.of(server));
    }
}