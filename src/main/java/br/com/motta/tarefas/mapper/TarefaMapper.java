package br.com.motta.tarefas.mapper;

import br.com.motta.tarefas.dto.TarefaRequestDTO;
import br.com.motta.tarefas.dto.TarefaResponseDTO;
import br.com.motta.tarefas.model.Categoria;
import br.com.motta.tarefas.model.Tarefa;

public class TarefaMapper {

    public static TarefaResponseDTO toDto(Tarefa tarefa) {

        String nomeCategoria = tarefa.getCategoria() != null
        ? tarefa.getCategoria().getNome()
        : "Sem categoria";

        return new TarefaResponseDTO(tarefa.getId(),
                tarefa.getTitulo(),
                tarefa.getDescricao(),
                tarefa.getDataCriacao(),
                tarefa.getPrazo(),
                tarefa.getStatus(),
                nomeCategoria);
    }

    public static Tarefa toEntity(TarefaRequestDTO dto, Categoria categoria) {
        Tarefa tarefa = new Tarefa();
        tarefa.setTitulo(dto.titulo());
        tarefa.setDescricao(dto.descricao());
        tarefa.setPrazo(dto.prazo());
        tarefa.setStatus(dto.status());
        tarefa.setCategoria(categoria);
        return tarefa;
    }
}
