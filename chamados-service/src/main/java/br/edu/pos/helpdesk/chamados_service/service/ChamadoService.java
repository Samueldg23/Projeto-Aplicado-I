package br.edu.pos.helpdesk.chamados_service.service;

import br.edu.pos.helpdesk.chamados_service.client.CatalogoClient;
import br.edu.pos.helpdesk.chamados_service.dto.AtribuicaoDTO;
import br.edu.pos.helpdesk.chamados_service.dto.ChamadoRequestDTO;
import br.edu.pos.helpdesk.chamados_service.dto.ChamadoResponseDTO;
import br.edu.pos.helpdesk.chamados_service.dto.ChamadoUpdateDTO;
import br.edu.pos.helpdesk.chamados_service.dto.EncerramentoDTO;
import br.edu.pos.helpdesk.chamados_service.dto.HistoricoResponseDTO;
import br.edu.pos.helpdesk.chamados_service.dto.ServicoResumoDTO;
import br.edu.pos.helpdesk.chamados_service.exception.CatalogoIndisponivelException;
import br.edu.pos.helpdesk.chamados_service.exception.RecursoNaoEncontradoException;
import br.edu.pos.helpdesk.chamados_service.exception.RegraNegocioException;
import br.edu.pos.helpdesk.chamados_service.model.Chamado;
import br.edu.pos.helpdesk.chamados_service.model.ChamadoHistorico;
import br.edu.pos.helpdesk.chamados_service.model.StatusChamado;
import br.edu.pos.helpdesk.chamados_service.repository.ChamadoHistoricoRepository;
import br.edu.pos.helpdesk.chamados_service.repository.ChamadoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChamadoService {

    private final ChamadoRepository repository;
    private final ChamadoHistoricoRepository historicoRepository;
    private final CatalogoClient catalogoClient;

    public ChamadoService(ChamadoRepository repository, ChamadoHistoricoRepository historicoRepository,
                          CatalogoClient catalogoClient) {
        this.repository = repository;
        this.historicoRepository = historicoRepository;
        this.catalogoClient = catalogoClient;
    }

    @Transactional(readOnly = true)
    public List<ChamadoResponseDTO> listar() {
        return repository.findAll().stream().map(ChamadoResponseDTO::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public ChamadoResponseDTO buscarPorId(Long id) {
        return ChamadoResponseDTO.fromEntity(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<HistoricoResponseDTO> listarHistorico(Long id) {
        buscar(id);
        return historicoRepository.findByChamadoIdOrderById(id).stream()
                .map(HistoricoResponseDTO::fromEntity)
                .toList();
    }

    @Transactional
    public ChamadoResponseDTO abrir(ChamadoRequestDTO dto) {
        ServicoResumoDTO servico = catalogoClient.buscarServico(dto.servicoId());

        Chamado chamado = new Chamado();
        chamado.setTitulo(dto.titulo());
        chamado.setDescricao(dto.descricao());
        chamado.setSolicitante(dto.solicitante());
        chamado.setServicoId(dto.servicoId());
        chamado.setDataAbertura(LocalDateTime.now());

        if (servico.veioDoFallback()) {
            chamado.setStatus(StatusChamado.AGUARDANDO_CLASSIFICACAO);
            repository.save(chamado);
            registrarHistorico(chamado, null, "Aberto sem prioridade e prazo: catálogo indisponível");
            return ChamadoResponseDTO.fromEntity(chamado);
        }

        aplicarSla(chamado, servico);
        chamado.setStatus(StatusChamado.ABERTO);
        repository.save(chamado);
        registrarHistorico(chamado, null, "Chamado aberto");
        return ChamadoResponseDTO.fromEntity(chamado);
    }

    @Transactional
    public ChamadoResponseDTO classificar(Long id) {
        Chamado chamado = buscar(id);
        validarMudanca(chamado, StatusChamado.ABERTO);

        ServicoResumoDTO servico = catalogoClient.buscarServico(chamado.getServicoId());
        if (servico.veioDoFallback()) {
            throw new CatalogoIndisponivelException(
                    "O catálogo de serviços continua indisponível. Tente classificar o chamado mais tarde");
        }

        aplicarSla(chamado, servico);
        return mudarStatus(chamado, StatusChamado.ABERTO, "Prioridade e prazo definidos pelo SLA");
    }

    @Transactional
    public ChamadoResponseDTO atualizar(Long id, ChamadoUpdateDTO dto) {
        Chamado chamado = buscar(id);
        if (chamado.getStatus() == StatusChamado.ENCERRADO || chamado.getStatus() == StatusChamado.CANCELADO) {
            throw new RegraNegocioException("Não é possível alterar um chamado " + chamado.getStatus());
        }
        chamado.setTitulo(dto.titulo());
        chamado.setDescricao(dto.descricao());
        chamado.setSolicitante(dto.solicitante());
        return ChamadoResponseDTO.fromEntity(repository.save(chamado));
    }

    @Transactional
    public ChamadoResponseDTO atribuir(Long id, AtribuicaoDTO dto) {
        Chamado chamado = buscar(id);
        validarMudanca(chamado, StatusChamado.EM_ATENDIMENTO);
        chamado.setTecnico(dto.tecnico());
        return mudarStatus(chamado, StatusChamado.EM_ATENDIMENTO, "Atribuído para " + dto.tecnico());
    }

    @Transactional
    public ChamadoResponseDTO encerrar(Long id, EncerramentoDTO dto) {
        Chamado chamado = buscar(id);
        validarMudanca(chamado, StatusChamado.ENCERRADO);
        chamado.setSolucao(dto.solucao());
        chamado.setDataEncerramento(LocalDateTime.now());
        return mudarStatus(chamado, StatusChamado.ENCERRADO, dto.solucao());
    }

    @Transactional
    public ChamadoResponseDTO cancelar(Long id) {
        Chamado chamado = buscar(id);
        validarMudanca(chamado, StatusChamado.CANCELADO);
        chamado.setDataEncerramento(LocalDateTime.now());
        return mudarStatus(chamado, StatusChamado.CANCELADO, "Chamado cancelado");
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(buscar(id));
    }

    public ServicoResumoDTO consultarServico(Long servicoId) {
        return catalogoClient.buscarServico(servicoId);
    }

    private void aplicarSla(Chamado chamado, ServicoResumoDTO servico) {
        if (!servico.ativo()) {
            throw new RegraNegocioException("O serviço '" + servico.nome() + "' está inativo no catálogo");
        }
        chamado.setServicoNome(servico.nome());
        chamado.setPrioridade(servico.prioridade());
        chamado.setPrazo(chamado.getDataAbertura().plusHours(servico.prazoHoras()));
    }

    private void validarMudanca(Chamado chamado, StatusChamado novo) {
        if (!chamado.getStatus().podeMudarPara(novo)) {
            throw new RegraNegocioException(
                    "Mudança de status inválida: de " + chamado.getStatus() + " para " + novo);
        }
    }

    private ChamadoResponseDTO mudarStatus(Chamado chamado, StatusChamado novo, String observacao) {
        StatusChamado anterior = chamado.getStatus();
        chamado.setStatus(novo);
        repository.save(chamado);
        registrarHistorico(chamado, anterior, observacao);
        return ChamadoResponseDTO.fromEntity(chamado);
    }

    private void registrarHistorico(Chamado chamado, StatusChamado anterior, String observacao) {
        historicoRepository.save(new ChamadoHistorico(chamado, anterior, chamado.getStatus(), observacao));
    }

    private Chamado buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Chamado não encontrado com ID: " + id));
    }

}
