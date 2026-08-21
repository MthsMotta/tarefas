package br.com.motta.tarefas.service;


import br.com.motta.tarefas.dto.TarefaRequestDTO;
import br.com.motta.tarefas.dto.TarefaResponseDTO;
import br.com.motta.tarefas.exception.RecursoNaoEncontradoException;
import br.com.motta.tarefas.mapper.TarefaMapper;
import br.com.motta.tarefas.model.Categoria;
import br.com.motta.tarefas.model.Status;
import br.com.motta.tarefas.model.Tarefa;
import br.com.motta.tarefas.repository.CategoriaRepository;
import br.com.motta.tarefas.repository.TarefaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TarefaServiceImpl implements TarefaService {

    private final TarefaRepository tarefaRepository;
    private final CategoriaRepository categoriaRepository;

    public TarefaServiceImpl(TarefaRepository tarefaRepository, CategoriaRepository categoriaRepository) {
        this.tarefaRepository = tarefaRepository;
        this.categoriaRepository = categoriaRepository;
    }


    @Override
    public TarefaResponseDTO criar(TarefaRequestDTO dto) {
        Categoria categoria = Optional.ofNullable(dto.categoriaId())
                .map(id -> categoriaRepository.findById(id)
                        .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada")))
                        .orElse(null);
        Tarefa tarefa = TarefaMapper.toEntity(dto, categoria);
        return TarefaMapper.toDto(tarefaRepository.save(tarefa));
    }

    @Override
    public List<TarefaResponseDTO> listar() {
        List<Tarefa> tarefas = tarefaRepository.findAllByOrderByPrazoAsc();
        return tarefas.stream().map(TarefaMapper::toDto).toList();
    }

    @Override
    public List<TarefaResponseDTO> listarPorStatus(Status status) {
        List<Tarefa> tarefasFiltradasPorStatus = tarefaRepository.findByStatus(status);
        return tarefasFiltradasPorStatus.stream().map(TarefaMapper::toDto).toList();
    }

    @Override
    public List<TarefaResponseDTO> listarPorCategoria(Long categoriaId) {
        List<Tarefa> tarefasFiltradasPorCategoria = tarefaRepository.findByCategoriaId(categoriaId);
        return tarefasFiltradasPorCategoria.stream().map(TarefaMapper::toDto).toList();
    }

    @Override
    @Transactional
    public TarefaResponseDTO atualizar(Long id, TarefaRequestDTO dto) {
        Tarefa tarefa = tarefaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tarefa não encontrada"));
        tarefa.setTitulo(dto.titulo());
        tarefa.setDescricao(dto.descricao());
        tarefa.setPrazo(dto.prazo());
        tarefa.setStatus(dto.status());
        Categoria categoria = Optional.ofNullable(dto.categoriaId())
                .map(categoriaId -> categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException ("Categoria não encontrada")))
                .orElse(null);
        tarefa.setCategoria(categoria);
        return TarefaMapper.toDto(tarefaRepository.save(tarefa));
    }

    @Override
    @Transactional
    public TarefaResponseDTO atualizarStatus(Long id, Status novoStatus) {
        Tarefa tarefa = tarefaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tarefa não encontrada"));
        tarefa.setStatus(novoStatus);
        return TarefaMapper.toDto(tarefaRepository.save(tarefa));
    }

    @Override
    public void excluir(Long id) {
        Tarefa tarefa = tarefaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tarefa não encontrada"));
        tarefaRepository.delete(tarefa);
    }
}
