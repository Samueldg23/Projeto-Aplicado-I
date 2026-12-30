package br.edu.pos.helpdesk.catalogo_servicos.dto;

import br.edu.pos.helpdesk.catalogo_servicos.model.Prioridade;
import br.edu.pos.helpdesk.catalogo_servicos.model.Sla;

public record SlaResponseDTO(
        Long id,
        String nome,
        Prioridade prioridade,
        Integer prazoHoras
) {

    public static SlaResponseDTO fromEntity(Sla sla) {
        return new SlaResponseDTO(sla.getId(), sla.getNome(), sla.getPrioridade(), sla.getPrazoHoras());
    }

}
