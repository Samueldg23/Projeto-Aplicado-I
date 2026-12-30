package br.edu.pos.helpdesk.catalogo_servicos.service;

import br.edu.pos.helpdesk.catalogo_servicos.dto.CategoriaRequestDTO;
import br.edu.pos.helpdesk.catalogo_servicos.dto.CategoriaResponseDTO;
import br.edu.pos.helpdesk.catalogo_servicos.exception.RecursoNaoEncontradoException;
import br.edu.pos.helpdesk.catalogo_servicos.model.Categoria;
import br.edu.pos.helpdesk.catalogo_servicos.repository.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository repository;

    public CategoriaService(CategoriaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponseDTO> listar() {
        return repository.findAll().stream().map(CategoriaResponseDTO::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponseDTO buscarPorId(Long id) {
        return CategoriaResponseDTO.fromEntity(buscar(id));
    }

    @Transactional
    public CategoriaResponseDTO criar(CategoriaRequestDTO dto) {
        return salvar(new Categoria(), dto);
    }

    @Transactional
    public CategoriaResponseDTO atualizar(Long id, CategoriaRequestDTO dto) {
        return salvar(buscar(id), dto);
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(buscar(id));
    }

    private CategoriaResponseDTO salvar(Categoria categoria, CategoriaRequestDTO dto) {
        categoria.setNome(dto.nome());
        categoria.setDescricao(dto.descricao());
        return CategoriaResponseDTO.fromEntity(repository.save(categoria));
    }

    private Categoria buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada com ID: " + id));
    }

}
