package br.edu.pos.helpdesk.catalogo_servicos.dto;

import br.edu.pos.helpdesk.catalogo_servicos.model.Prioridade;
import br.edu.pos.helpdesk.catalogo_servicos.model.Servico;

public record ServicoResponseDTO(
        Long id,
        String nome,
        String descricao,
        Boolean ativo,
        Long categoriaId,
        String categoria,
        Long slaId,
        Prioridade prioridade,
        Integer prazoHoras,
        String instanciaOrigem
) {

    public static ServicoResponseDTO fromEntity(Servico servico, String instanciaOrigem) {
        return new ServicoResponseDTO(
                servico.getId(),
                servico.getNome(),
                servico.getDescricao(),
                servico.getAtivo(),
                servico.getCategoria().getId(),
                servico.getCategoria().getNome(),
                servico.getSla().getId(),
                servico.getSla().getPrioridade(),
                servico.getSla().getPrazoHoras(),
                instanciaOrigem);
    }

}
