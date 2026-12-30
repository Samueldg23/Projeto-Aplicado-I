package br.edu.pos.helpdesk.chamados_service.controller;

import br.edu.pos.helpdesk.chamados_service.dto.AtribuicaoDTO;
import br.edu.pos.helpdesk.chamados_service.dto.ChamadoRequestDTO;
import br.edu.pos.helpdesk.chamados_service.dto.ChamadoResponseDTO;
import br.edu.pos.helpdesk.chamados_service.dto.ChamadoUpdateDTO;
import br.edu.pos.helpdesk.chamados_service.dto.EncerramentoDTO;
import br.edu.pos.helpdesk.chamados_service.dto.HistoricoResponseDTO;
import br.edu.pos.helpdesk.chamados_service.dto.ServicoResumoDTO;
import br.edu.pos.helpdesk.chamados_service.model.StatusChamado;
import br.edu.pos.helpdesk.chamados_service.service.ChamadoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/chamados")
public class ChamadoController {

    private final ChamadoService service;

    public ChamadoController(ChamadoService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<ChamadoResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChamadoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping("/{id}/historico")
    public ResponseEntity<List<HistoricoResponseDTO>> listarHistorico(@PathVariable Long id) {
        return ResponseEntity.ok(service.listarHistorico(id));
    }

    @GetMapping("/consultar-servico/{servicoId}")
    public ResponseEntity<ServicoResumoDTO> consultarServico(@PathVariable Long servicoId) {
        return ResponseEntity.ok(service.consultarServico(servicoId));
    }

    @PostMapping
    public ResponseEntity<ChamadoResponseDTO> abrir(@Valid @RequestBody ChamadoRequestDTO dto) {
        ChamadoResponseDTO chamado = service.abrir(dto);
        if (chamado.status() == StatusChamado.AGUARDANDO_CLASSIFICACAO) {
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(chamado);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(chamado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ChamadoResponseDTO> atualizar(@PathVariable Long id, @Valid @RequestBody ChamadoUpdateDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @PatchMapping("/{id}/classificar")
    public ResponseEntity<ChamadoResponseDTO> classificar(@PathVariable Long id) {
        return ResponseEntity.ok(service.classificar(id));
    }

    @PatchMapping("/{id}/atribuir")
    public ResponseEntity<ChamadoResponseDTO> atribuir(@PathVariable Long id, @Valid @RequestBody AtribuicaoDTO dto) {
        return ResponseEntity.ok(service.atribuir(id, dto));
    }

    @PatchMapping("/{id}/encerrar")
    public ResponseEntity<ChamadoResponseDTO> encerrar(@PathVariable Long id, @Valid @RequestBody EncerramentoDTO dto) {
        return ResponseEntity.ok(service.encerrar(id, dto));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<ChamadoResponseDTO> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(service.cancelar(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

}
