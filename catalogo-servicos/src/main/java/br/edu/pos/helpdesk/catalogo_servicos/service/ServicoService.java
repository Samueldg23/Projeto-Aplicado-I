package br.edu.pos.helpdesk.catalogo_servicos.service;

import br.edu.pos.helpdesk.catalogo_servicos.dto.ServicoRequestDTO;
import br.edu.pos.helpdesk.catalogo_servicos.dto.ServicoResponseDTO;
import br.edu.pos.helpdesk.catalogo_servicos.exception.RecursoNaoEncontradoException;
import br.edu.pos.helpdesk.catalogo_servicos.exception.RegraNegocioException;
import br.edu.pos.helpdesk.catalogo_servicos.model.Servico;
import br.edu.pos.helpdesk.catalogo_servicos.repository.CategoriaRepository;
import br.edu.pos.helpdesk.catalogo_servicos.repository.ServicoRepository;
import br.edu.pos.helpdesk.catalogo_servicos.repository.SlaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServicoService {

    private static final Logger log = LoggerFactory.getLogger(ServicoService.class);

    private final ServicoRepository repository;
    private final CategoriaRepository categoriaRepository;
    private final SlaRepository slaRepository;
    private final Environment environment;

    public ServicoService(ServicoRepository repository, CategoriaRepository categoriaRepository,
                          SlaRepository slaRepository, Environment environment) {
        this.repository = repository;
        this.categoriaRepository = categoriaRepository;
        this.slaRepository = slaRepository;
        this.environment = environment;
    }

    @Transactional(readOnly = true)
    public List<ServicoResponseDTO> listar() {
        return repository.findAll().stream().map(this::converter).toList();
    }

    @Transactional(readOnly = true)
    public ServicoResponseDTO buscarPorId(Long id) {
        log.info("[{}] Buscando serviço ID={}", instanciaAtual(), id);
        return converter(buscar(id));
    }

    @Transactional
    public ServicoResponseDTO criar(ServicoRequestDTO dto) {
        return salvar(new Servico(), dto);
    }

    @Transactional
    public ServicoResponseDTO atualizar(Long id, ServicoRequestDTO dto) {
        return salvar(buscar(id), dto);
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(buscar(id));
    }

    private ServicoResponseDTO salvar(Servico servico, ServicoRequestDTO dto) {
        servico.setNome(dto.nome());
        servico.setDescricao(dto.descricao());
        servico.setAtivo(dto.ativo());
        servico.setCategoria(categoriaRepository.findById(dto.categoriaId())
                .orElseThrow(() -> new RegraNegocioException("Categoria não encontrada com ID: " + dto.categoriaId())));
        servico.setSla(slaRepository.findById(dto.slaId())
                .orElseThrow(() -> new RegraNegocioException("SLA não encontrado com ID: " + dto.slaId())));
        return converter(repository.save(servico));
    }

    private Servico buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Serviço não encontrado com ID: " + id));
    }

    private ServicoResponseDTO converter(Servico servico) {
        return ServicoResponseDTO.fromEntity(servico, instanciaAtual());
    }

    private String instanciaAtual() {
        return "catalogo-servicos:" + environment.getProperty("local.server.port");
    }

}
