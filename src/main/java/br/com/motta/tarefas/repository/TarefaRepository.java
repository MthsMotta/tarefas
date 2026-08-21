package br.com.motta.tarefas.repository;

import br.com.motta.tarefas.model.Status;
import br.com.motta.tarefas.model.Tarefa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TarefaRepository extends JpaRepository<Tarefa, Long> {
    List<Tarefa> findAllByOrderByPrazoAsc();
    List<Tarefa> findByStatus(Status status);
    List<Tarefa> findByCategoriaId(Long categoriaId);
    List<Tarefa> findByPrazoBeforeAndStatusNotIn(LocalDate hoje, List<Status> statusExcluidos);
}
