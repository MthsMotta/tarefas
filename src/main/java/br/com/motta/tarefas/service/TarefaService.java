package br.com.motta.tarefas.service;

import br.com.motta.tarefas.dto.TarefaRequestDTO;
import br.com.motta.tarefas.dto.TarefaResponseDTO;
import br.com.motta.tarefas.model.Status;

import java.time.LocalDate;
import java.util.List;

public interface TarefaService {
    TarefaResponseDTO criar(TarefaRequestDTO dto);
    List<TarefaResponseDTO> listar();
    List<TarefaResponseDTO> listarPorStatus(Status status);
    List<TarefaResponseDTO> listarPorCategoria(Long categoriaId);
    TarefaResponseDTO atualizar(Long id, TarefaRequestDTO dto);
    TarefaResponseDTO atualizarStatus(Long id, Status novoStatus);
    void excluir(Long id);
}
