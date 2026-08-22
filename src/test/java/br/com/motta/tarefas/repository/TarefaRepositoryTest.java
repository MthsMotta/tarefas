package br.com.motta.tarefas.repository;

import br.com.motta.tarefas.dto.TarefaRequestDTO;
import br.com.motta.tarefas.mapper.TarefaMapper;
import br.com.motta.tarefas.model.Categoria;
import br.com.motta.tarefas.model.Status;
import br.com.motta.tarefas.model.Tarefa;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@DataJpaTest
@ActiveProfiles("test")
class TarefaRepositoryTest {

    @Autowired
    EntityManager entityManager;

    @Autowired
    TarefaRepository tarefaRepository;

    @Test
    @DisplayName("Should get all tasks ordered by deadline ascending")
    void findAllByOrderByPrazoAsc() {
        TarefaRequestDTO tarefaUm = new TarefaRequestDTO(
                "TarefaUm",
                "Desc tf1",
                LocalDate.now().plusDays(4),
                Status.PENDENTE,
                null);
        TarefaRequestDTO tarefaDois = new TarefaRequestDTO(
                "TarefaDois",
                "Desc tf2",
                LocalDate.now().plusDays(2),
                Status.PENDENTE,
                null);
        TarefaRequestDTO tarefaTres = new TarefaRequestDTO(
                "TarefaTres",
                "Desc tf3",
                LocalDate.now().plusDays(3),
                Status.PENDENTE,
                null);
        this.createTarefa(tarefaUm);
        this.createTarefa(tarefaDois);
        this.createTarefa(tarefaTres);
        List<Tarefa> result = this.tarefaRepository.findAllByOrderByPrazoAsc();
        assertThat(result).hasSize(3)
                .isSortedAccordingTo(Comparator.comparing(Tarefa::getPrazo));
    }

    @Test
    @DisplayName("Should get tasks successfully from DB")
    void findByStatusSuccess() {
        TarefaRequestDTO dtoPendente = new TarefaRequestDTO(
                "Tarefa Pendente",
                "Descrição da tarefa",
                LocalDate.now().plusDays(5),
                Status.PENDENTE,
                null);
        TarefaRequestDTO dtoConcluida = new TarefaRequestDTO(
                "Configurar ambiente Docker",
                "Instalar Docker Desktop e validar virtualização",
                LocalDate.now().minusDays(2),
                Status.CONCLUIDA,
                null
        );
        this.createTarefa(dtoPendente);
        this.createTarefa(dtoConcluida);
        List<Tarefa> result = this.tarefaRepository.findByStatus(Status.PENDENTE);

        assertThat(result)
                .hasSize(1)
                .allMatch(tarefa -> tarefa.getStatus() == Status.PENDENTE);
    }

    @Test
    @DisplayName("Should get tasks successfully from DB finding by category id")
    void findByCategoriaId() {
        Categoria categoria = new Categoria();
        categoria.setNome("Tarefa Categoria");

        TarefaRequestDTO dtoTarefa = new TarefaRequestDTO(
                "tarefa categoria",
                "Descricao da tarefa",
                LocalDate.now(),
                Status.PENDENTE,
                null);
        this.createTarefa(dtoTarefa, categoria);
        List<Tarefa> result = this.tarefaRepository.findByCategoriaId(categoria.getId());
        assertThat(result).hasSize(1)
                .allMatch(tarefa -> tarefa.getCategoria().getId().equals(categoria.getId()));
    }

    @Test
    @DisplayName("Should find tasks with expired deadline and pending status")
    void findByPrazoBeforeAndStatusNotIn() {
        TarefaRequestDTO tarefaPrazo =  new TarefaRequestDTO(
                "Tarefa atrasada",
                "Tarefa atrasada teste",
                LocalDate.now().minusDays(2),
                Status.PENDENTE,
                null);
        this.createTarefa(tarefaPrazo);
        List<Tarefa> result = this.tarefaRepository.findByPrazoBeforeAndStatusNotIn(LocalDate.now(), List.of(Status.CONCLUIDA, Status.ATRASADA));
        assertThat(result).hasSize(1)
                .allMatch(tarefa -> tarefa.getStatus() == Status.PENDENTE);
    }

    private Tarefa createTarefa(TarefaRequestDTO dto, Categoria categoria) {
        if(categoria != null){
            this.entityManager.persist(categoria);
        }
        Tarefa tarefa = TarefaMapper.toEntity(dto, categoria);
        this.entityManager.persist(tarefa);
        return tarefa;
    }

    private Tarefa createTarefa(TarefaRequestDTO dto) {
        return createTarefa(dto, null);
    }
}