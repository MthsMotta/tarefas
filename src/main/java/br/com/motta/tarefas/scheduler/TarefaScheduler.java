package br.com.motta.tarefas.scheduler;

import br.com.motta.tarefas.model.Status;
import br.com.motta.tarefas.model.Tarefa;
import br.com.motta.tarefas.repository.TarefaRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class TarefaScheduler {

    private final TarefaRepository tarefaRepository;


    public TarefaScheduler(TarefaRepository tarefaRepository) {
        this.tarefaRepository = tarefaRepository;
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void marcarTarefasAtrasadas(){
        List<Tarefa> tarefasVencidas = tarefaRepository
                .findByPrazoBeforeAndStatusNotIn(LocalDate.now(), List.of(Status.CONCLUIDA, Status.ATRASADA));
        tarefasVencidas.forEach(tarefa -> tarefa.setStatus(Status.ATRASADA));
        tarefaRepository.saveAll(tarefasVencidas);
    }
}
