package br.edu.pos.helpdesk.catalogo_servicos.repository;

import br.edu.pos.helpdesk.catalogo_servicos.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}
