package br.edu.pos.helpdesk.catalogo_servicos.dto;

import br.edu.pos.helpdesk.catalogo_servicos.model.Categoria;

public record CategoriaResponseDTO(
        Long id,
        String nome,
        String descricao
) {

    public static CategoriaResponseDTO fromEntity(Categoria categoria) {
        return new CategoriaResponseDTO(categoria.getId(), categoria.getNome(), categoria.getDescricao());
    }

}
