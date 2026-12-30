package br.edu.pos.helpdesk.catalogo_servicos.dto;

import br.edu.pos.helpdesk.catalogo_servicos.model.Prioridade;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SlaRequestDTO(
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 60, message = "O nome deve ter no máximo 60 caracteres")
        String nome,

        @NotNull(message = "A prioridade é obrigatória")
        Prioridade prioridade,

        @NotNull(message = "O prazo em horas é obrigatório")
        @Min(value = 1, message = "O prazo deve ser de pelo menos 1 hora")
        Integer prazoHoras
) {
}
