package br.com.motta.tarefas.dto;

import br.com.motta.tarefas.model.Status;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;

public record TarefaResponseDTO(Long id,
                                String titulo,
                                String descricao,
                                @JsonFormat(pattern = "dd-MM-yyyy") LocalDate dataCriacao,
                                @JsonFormat(pattern = "dd-MM-yyyy") LocalDate prazo,
                                Status status,
                                String categoriaNome) {
}
