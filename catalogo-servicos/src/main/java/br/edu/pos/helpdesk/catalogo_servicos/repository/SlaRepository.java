package br.edu.pos.helpdesk.catalogo_servicos.repository;

import br.edu.pos.helpdesk.catalogo_servicos.model.Sla;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SlaRepository extends JpaRepository<Sla, Long> {
}
