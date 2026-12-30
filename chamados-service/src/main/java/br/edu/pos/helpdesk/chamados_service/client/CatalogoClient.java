package br.edu.pos.helpdesk.chamados_service.client;

import br.edu.pos.helpdesk.chamados_service.dto.ServicoResumoDTO;
import br.edu.pos.helpdesk.chamados_service.exception.RegraNegocioException;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
public class CatalogoClient {

    private static final Logger log = LoggerFactory.getLogger(CatalogoClient.class);

    private final RestClient restClient;

    public CatalogoClient(@Qualifier("loadBalancedRestClientBuilder") RestClient.Builder builder) {
        this.restClient = builder.baseUrl("http://catalogo-servicos").build();
    }

    // O fallback fica no Retry porque ele é o mais externo: se ficasse no Circuit Breaker, o Retry nunca tentaria de novo
    @Retry(name = "catalogoRetry", fallbackMethod = "fallbackBuscarServico")
    @CircuitBreaker(name = "catalogoCB")
    @Bulkhead(name = "catalogoBulkhead")
    public ServicoResumoDTO buscarServico(Long servicoId) {
        log.info("Consultando o catálogo: servicoId={}", servicoId);
        return restClient.get()
                .uri("/servicos/{id}", servicoId)
                .retrieve()
                .body(ServicoResumoDTO.class);
    }

    public ServicoResumoDTO fallbackBuscarServico(Long servicoId, HttpClientErrorException.NotFound erro) {
        throw new RegraNegocioException("Serviço não encontrado no catálogo com ID: " + servicoId);
    }

    public ServicoResumoDTO fallbackBuscarServico(Long servicoId, Throwable causa) {
        log.warn("FALLBACK acionado: servicoId={} | motivo: {}", servicoId, causa.toString());
        return ServicoResumoDTO.indisponivel(servicoId);
    }

}
