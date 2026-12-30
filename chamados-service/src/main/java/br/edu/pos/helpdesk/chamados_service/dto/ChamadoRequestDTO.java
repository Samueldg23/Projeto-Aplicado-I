package br.edu.pos.helpdesk.chamados_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChamadoRequestDTO(
        @NotBlank(message = "O título é obrigatório")
        @Size(max = 120, message = "O título deve ter no máximo 120 caracteres")
        String titulo,

        @NotBlank(message = "A descrição é obrigatória")
        @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres")
        String descricao,

        @NotBlank(message = "O solicitante é obrigatório")
        @Size(max = 100, message = "O solicitante deve ter no máximo 100 caracteres")
        String solicitante,

        @NotNull(message = "O serviço é obrigatório")
        Long servicoId
) {
}
