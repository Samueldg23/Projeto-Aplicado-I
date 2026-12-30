package br.edu.pos.helpdesk.catalogo_servicos.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI catalogoOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Catálogo de Serviços API")
                        .description("Serviços de TI, categorias e SLAs do Help Desk")
                        .version("1.0.0"))
                .servers(List.of(
                        new Server().url("http://localhost:8080/api").description("Via API Gateway"),
                        new Server().url("http://localhost:8081").description("Direto na instância 1")));
    }

}
