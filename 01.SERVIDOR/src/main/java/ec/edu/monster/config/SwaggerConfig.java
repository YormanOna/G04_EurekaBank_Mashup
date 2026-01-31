package ec.edu.monster.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuración de Swagger/OpenAPI para documentación automática de la API REST.
 * 
 * Acceso a la documentación:
 * - Swagger UI: http://localhost:8085/swagger-ui.html
 * - API Docs JSON: http://localhost:8085/v3/api-docs
 */
@Configuration
public class SwaggerConfig {
    
    @Bean
    public OpenAPI eurekaBankOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("EurekaBank API - Sistema de Control de Concurrencia")
                        .version("1.0.0"))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8085")
                                .description("Servidor de Desarrollo Local")
                ));
    }
}
