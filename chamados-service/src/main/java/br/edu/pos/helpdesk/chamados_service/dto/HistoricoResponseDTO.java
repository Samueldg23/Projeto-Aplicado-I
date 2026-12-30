package br.edu.pos.helpdesk.chamados_service.dto;

import br.edu.pos.helpdesk.chamados_service.model.ChamadoHistorico;
import br.edu.pos.helpdesk.chamados_service.model.StatusChamado;

import java.time.LocalDateTime;

public record HistoricoResponseDTO(
        StatusChamado statusAnterior,
        StatusChamado statusNovo,
        String observacao,
        LocalDateTime dataMudanca
) {

    public static HistoricoResponseDTO fromEntity(ChamadoHistorico historico) {
        return new HistoricoResponseDTO(
                historico.getStatusAnterior(),
                historico.getStatusNovo(),
                historico.getObservacao(),
                historico.getDataMudanca());
    }

}
