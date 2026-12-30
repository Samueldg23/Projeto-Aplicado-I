package br.edu.pos.helpdesk.chamados_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI chamadosOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Chamados API")
                        .description("Abertura, atribuição e encerramento de chamados do Help Desk")
                        .version("1.0.0"))
                .servers(List.of(
                        new Server().url("http://localhost:8080/api").description("Via API Gateway"),
                        new Server().url("http://localhost:8082").description("Direto na instância")));
    }

}
