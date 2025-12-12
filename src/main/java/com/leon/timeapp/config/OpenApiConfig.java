package com.leon.timeapp.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Time App API",
                version = "1.0",
                description = "API для работы с временными метками"
        ),
        servers = {@Server(url = "http://localhost:8080", description = """
        Swagger Open API для  тестовое технического задания в Leon
        """)
        }
)
public class OpenApiConfig {
}
