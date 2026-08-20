package br.com.motta.tarefas.dto;

import br.com.motta.tarefas.model.Status;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TarefaRequestDTO(@Size(max = 100) @NotBlank String titulo,
                               @Size(max = 500) @NotBlank String descricao,
                               @NotNull @JsonFormat(pattern = "dd-MM-yyyy") LocalDate prazo,
                               @NotNull Status status,
                               Long categoriaId) {
}
