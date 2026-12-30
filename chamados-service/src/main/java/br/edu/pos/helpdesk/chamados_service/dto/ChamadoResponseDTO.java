package br.edu.pos.helpdesk.chamados_service.dto;

import br.edu.pos.helpdesk.chamados_service.model.Chamado;
import br.edu.pos.helpdesk.chamados_service.model.Prioridade;
import br.edu.pos.helpdesk.chamados_service.model.StatusChamado;

import java.time.LocalDateTime;

public record ChamadoResponseDTO(
        Long id,
        String titulo,
        String descricao,
        String solicitante,
        String tecnico,
        Long servicoId,
        String servicoNome,
        Prioridade prioridade,
        StatusChamado status,
        LocalDateTime dataAbertura,
        LocalDateTime prazo,
        LocalDateTime dataEncerramento,
        String solucao
) {

    public static ChamadoResponseDTO fromEntity(Chamado chamado) {
        return new ChamadoResponseDTO(
                chamado.getId(),
                chamado.getTitulo(),
                chamado.getDescricao(),
                chamado.getSolicitante(),
                chamado.getTecnico(),
                chamado.getServicoId(),
                chamado.getServicoNome(),
                chamado.getPrioridade(),
                chamado.getStatus(),
                chamado.getDataAbertura(),
                chamado.getPrazo(),
                chamado.getDataEncerramento(),
                chamado.getSolucao());
    }

}
