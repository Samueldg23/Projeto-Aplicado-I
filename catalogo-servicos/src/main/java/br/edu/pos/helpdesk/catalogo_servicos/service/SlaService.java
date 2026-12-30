package br.edu.pos.helpdesk.catalogo_servicos.service;

import br.edu.pos.helpdesk.catalogo_servicos.dto.SlaRequestDTO;
import br.edu.pos.helpdesk.catalogo_servicos.dto.SlaResponseDTO;
import br.edu.pos.helpdesk.catalogo_servicos.exception.RecursoNaoEncontradoException;
import br.edu.pos.helpdesk.catalogo_servicos.model.Sla;
import br.edu.pos.helpdesk.catalogo_servicos.repository.SlaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SlaService {

    private final SlaRepository repository;

    public SlaService(SlaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<SlaResponseDTO> listar() {
        return repository.findAll().stream().map(SlaResponseDTO::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public SlaResponseDTO buscarPorId(Long id) {
        return SlaResponseDTO.fromEntity(buscar(id));
    }

    @Transactional
    public SlaResponseDTO criar(SlaRequestDTO dto) {
        return salvar(new Sla(), dto);
    }

    @Transactional
    public SlaResponseDTO atualizar(Long id, SlaRequestDTO dto) {
        return salvar(buscar(id), dto);
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(buscar(id));
    }

    private SlaResponseDTO salvar(Sla sla, SlaRequestDTO dto) {
        sla.setNome(dto.nome());
        sla.setPrioridade(dto.prioridade());
        sla.setPrazoHoras(dto.prazoHoras());
        return SlaResponseDTO.fromEntity(repository.save(sla));
    }

    private Sla buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("SLA não encontrado com ID: " + id));
    }

}
