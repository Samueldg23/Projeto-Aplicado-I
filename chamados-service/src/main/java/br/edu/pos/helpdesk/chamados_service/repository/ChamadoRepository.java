package br.edu.pos.helpdesk.chamados_service.repository;

import br.edu.pos.helpdesk.chamados_service.model.Chamado;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChamadoRepository extends JpaRepository<Chamado, Long> {
}
