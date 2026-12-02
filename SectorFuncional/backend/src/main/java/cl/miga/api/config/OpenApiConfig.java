package cl.miga.api.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI migaOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Miga · API REST")
                        .version("v1")
                        .description("API de la pastelería artesana Miga: catálogo, pedidos personalizados, boletas, usuarios y reportes. "
                                + "Para probar endpoints protegidos: POST /api/v1/auth/login y pega el token en 'Authorize'."))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
