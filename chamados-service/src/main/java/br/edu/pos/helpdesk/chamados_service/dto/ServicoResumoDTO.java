package br.edu.pos.helpdesk.chamados_service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import br.edu.pos.helpdesk.chamados_service.model.Prioridade;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ServicoResumoDTO(
        Long id,
        String nome,
        Boolean ativo,
        Prioridade prioridade,
        Integer prazoHoras,
        String instanciaOrigem
) {

    public static ServicoResumoDTO indisponivel(Long id) {
        return new ServicoResumoDTO(id, "Catálogo indisponível no momento", null, null, null, "FALLBACK-LOCAL");
    }

    public boolean veioDoFallback() {
        return "FALLBACK-LOCAL".equals(instanciaOrigem);
    }

}
