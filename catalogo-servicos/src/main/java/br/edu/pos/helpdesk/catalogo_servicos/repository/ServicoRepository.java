package br.edu.pos.helpdesk.catalogo_servicos.repository;

import br.edu.pos.helpdesk.catalogo_servicos.model.Servico;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServicoRepository extends JpaRepository<Servico, Long> {
}
