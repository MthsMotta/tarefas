package br.com.motta.tarefas.util;

import br.com.motta.tarefas.dto.CategoriaRequestDTO;
import br.com.motta.tarefas.dto.TarefaRequestDTO;
import br.com.motta.tarefas.mapper.CategoriaMapper;
import br.com.motta.tarefas.mapper.TarefaMapper;
import br.com.motta.tarefas.model.Categoria;
import br.com.motta.tarefas.model.Tarefa;

public class TestDataFactory {

    public static Categoria criarCategoriaFake(Long id, CategoriaRequestDTO dto) {
        Categoria categoria = CategoriaMapper.toEntity(dto);
        categoria.setId(id);
        return categoria;
    }

    public static Tarefa criarTarefaFake(Long id, TarefaRequestDTO dto, Categoria categoria) {
        Tarefa tarefa = TarefaMapper.toEntity(dto, categoria);
        tarefa.setId(id);
        return tarefa;
    }
}
