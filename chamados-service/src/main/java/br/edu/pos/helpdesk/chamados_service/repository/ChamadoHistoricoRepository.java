package br.edu.pos.helpdesk.chamados_service.repository;

import br.edu.pos.helpdesk.chamados_service.model.ChamadoHistorico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChamadoHistoricoRepository extends JpaRepository<ChamadoHistorico, Long> {

    List<ChamadoHistorico> findByChamadoIdOrderById(Long chamadoId);

}
