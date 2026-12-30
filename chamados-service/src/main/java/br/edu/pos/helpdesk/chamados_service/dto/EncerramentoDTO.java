package br.edu.pos.helpdesk.chamados_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EncerramentoDTO(
        @NotBlank(message = "A solução é obrigatória")
        @Size(max = 500, message = "A solução deve ter no máximo 500 caracteres")
        String solucao
) {
}
