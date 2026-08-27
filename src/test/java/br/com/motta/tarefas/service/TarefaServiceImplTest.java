package br.com.motta.tarefas.service;

import br.com.motta.tarefas.dto.CategoriaRequestDTO;
import br.com.motta.tarefas.dto.TarefaRequestDTO;
import br.com.motta.tarefas.dto.TarefaResponseDTO;
import br.com.motta.tarefas.exception.RecursoNaoEncontradoException;
import br.com.motta.tarefas.model.Categoria;
import br.com.motta.tarefas.model.Status;
import br.com.motta.tarefas.model.Tarefa;
import br.com.motta.tarefas.repository.CategoriaRepository;
import br.com.motta.tarefas.repository.TarefaRepository;
import br.com.motta.tarefas.util.TestDataFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TarefaServiceImplTest {

    @Mock
    private TarefaRepository tarefaRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private TarefaServiceImpl tarefaService;

    @Test
    @DisplayName("Should create task successfully")
    void criar() {
        TarefaRequestDTO tarefa = new TarefaRequestDTO("Teste",
                "Teste desc",
                LocalDate.of(2029, 12, 21),
                Status.PENDENTE,
                null);
        Tarefa tarefaSalva = TestDataFactory.criarTarefaFake(1L, tarefa, null);
        when(tarefaRepository.save(any(Tarefa.class))).thenReturn(tarefaSalva);
        TarefaResponseDTO resultado = tarefaService.criar(tarefa);

        assertThat(resultado.id().equals(1L));
        assertThat(resultado.titulo().equals("Teste"));
    }

    @Test
    @DisplayName("Should create task successfully with category")
    void criarCase2() {
        CategoriaRequestDTO categoria = new CategoriaRequestDTO("CategoriaTeste");
        Categoria categoriaSalva = TestDataFactory.criarCategoriaFake(1L, categoria);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoriaSalva));
        TarefaRequestDTO tarefa = new TarefaRequestDTO("Teste",
                "Teste desc",
                LocalDate.of(2029, 12, 21),
                Status.PENDENTE,
                1L);
        Tarefa tarefaSalva = TestDataFactory.criarTarefaFake(1L, tarefa, categoriaSalva);
        when(tarefaRepository.save(any(Tarefa.class))).thenReturn(tarefaSalva);
        TarefaResponseDTO resultado = tarefaService.criar(tarefa);

        assertThat(resultado.categoriaNome()).isEqualTo("CategoriaTeste");
    }

    @Test
    @DisplayName("Should throw an exception when category id doesn't exist")
    void criarCase3() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.empty());
        TarefaRequestDTO tarefa = new TarefaRequestDTO("Teste",
                "Teste desc",
                LocalDate.of(2029, 12, 21),
                Status.PENDENTE,
                1L);
        assertThatExceptionOfType(RecursoNaoEncontradoException.class)
                .isThrownBy(() -> tarefaService.criar(tarefa)).withMessage("Categoria não encontrada");
        verify(tarefaRepository, never()).save(any(Tarefa.class));
    }

    @Test
    @DisplayName("Should list all tasks in order of increasing deadlines")
    void listar() {
        TarefaRequestDTO tarefa = new TarefaRequestDTO("Teste",
                "Teste desc",
                LocalDate.of(2029, 12, 21),
                Status.PENDENTE,
                null);
        Tarefa tarefaSalva = TestDataFactory.criarTarefaFake(1L, tarefa, null);

        TarefaRequestDTO tarefaDois = new TarefaRequestDTO("Teste",
                "Teste desc",
                LocalDate.of(2029, 12, 27),
                Status.PENDENTE,
                null);
        Tarefa tarefaSalvaDois = TestDataFactory.criarTarefaFake(2L, tarefaDois, null);

        TarefaRequestDTO tarefaTres = new TarefaRequestDTO("Teste",
                "Teste desc",
                LocalDate.of(2029, 12, 30),
                Status.PENDENTE,
                null);
        Tarefa tarefaSalvaTres = TestDataFactory.criarTarefaFake(3L, tarefaTres, null);

        when(tarefaRepository.findAllByOrderByPrazoAsc()).thenReturn(List.of(tarefaSalva, tarefaSalvaDois, tarefaSalvaTres));

        List<TarefaResponseDTO> resultado = tarefaService.listar();

        assertThat(resultado).hasSize(3).isSortedAccordingTo(Comparator.comparing(TarefaResponseDTO::prazo));
    }

    @Test
    @DisplayName("Should return an empty list")
    void listarCase2() {
        when(tarefaRepository.findAllByOrderByPrazoAsc()).thenReturn(List.of());
        List<TarefaResponseDTO> resultado = tarefaService.listar();
        assertThat(resultado).isEmpty();
    }

    @Test
    @DisplayName("Should return a list of tasks by status")
    void listarPorStatus() {
        TarefaRequestDTO tarefa = new TarefaRequestDTO("Teste",
                "Teste desc",
                LocalDate.of(2029, 12, 21),
                Status.PENDENTE,
                null);
        Tarefa tarefaSalva = TestDataFactory.criarTarefaFake(1L, tarefa, null);

        TarefaRequestDTO tarefaDois = new TarefaRequestDTO("Teste",
                "Teste desc",
                LocalDate.of(2029, 12, 27),
                Status.PENDENTE,
                null);
        Tarefa tarefaSalvaDois = TestDataFactory.criarTarefaFake(2L, tarefaDois, null);

        TarefaRequestDTO tarefaTres = new TarefaRequestDTO("Teste",
                "Teste desc",
                LocalDate.of(2029, 12, 30),
                Status.CONCLUIDA,
                null);
        Tarefa tarefaSalvaTres = TestDataFactory.criarTarefaFake(3L, tarefaTres, null);

        when(tarefaRepository.findByStatus(Status.PENDENTE)).thenReturn(List.of(tarefaSalva, tarefaSalvaDois));

        List<TarefaResponseDTO> resultado = tarefaService.listarPorStatus(Status.PENDENTE);

        assertThat(resultado).hasSize(2).allMatch(task -> task.status() == Status.PENDENTE);
        verify(tarefaRepository).findByStatus(Status.PENDENTE);
    }

    @Test
    @DisplayName("Should return an empty list by status")
    void listarPorStatusCase2() {
        when(tarefaRepository.findByStatus(Status.CONCLUIDA)).thenReturn(List.of());

        List<TarefaResponseDTO> resultado = tarefaService.listarPorStatus(Status.CONCLUIDA);

        assertThat(resultado).isEmpty();
        verify(tarefaRepository).findByStatus(Status.CONCLUIDA);
    }

    @Test
    @DisplayName("Should return an list by category")
    void listarPorCategoria() {
        CategoriaRequestDTO categoria = new CategoriaRequestDTO("CategoriaTeste");
        Categoria categoriaSalva = TestDataFactory.criarCategoriaFake(1L, categoria);
        TarefaRequestDTO tarefa = new TarefaRequestDTO("Teste",
                "Teste desc",
                LocalDate.of(2029, 12, 21),
                Status.PENDENTE,
                1L);
        Tarefa tarefaSalva = TestDataFactory.criarTarefaFake(1L, tarefa, categoriaSalva);

        CategoriaRequestDTO categoriaDois = new CategoriaRequestDTO("CategoriaTesteDois");
        Categoria categoriaSalvaDois = TestDataFactory.criarCategoriaFake(2L, categoriaDois);
        TarefaRequestDTO tarefaDois = new TarefaRequestDTO("Teste",
                "Teste desc",
                LocalDate.of(2029, 12, 21),
                Status.PENDENTE,
                2L);
        Tarefa tarefaSalvaDois = TestDataFactory.criarTarefaFake(2L, tarefaDois, categoriaSalvaDois);

        when(tarefaRepository.findByCategoriaId(1L)).thenReturn(List.of(tarefaSalva));
        List<TarefaResponseDTO> resultado = tarefaService.listarPorCategoria(1L);

        assertThat(resultado)
                .hasSize(1)
                .allMatch(task -> task.categoriaNome().equals("CategoriaTeste"));
        verify(tarefaRepository).findByCategoriaId(1L);
    }

    @Test
    @DisplayName("Should update the task successfully")
    void atualizar() {
        CategoriaRequestDTO categoria = new CategoriaRequestDTO("Categoria Teste");
        Categoria categoriaSalva = TestDataFactory.criarCategoriaFake(1L, categoria);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoriaSalva));
        TarefaRequestDTO tarefa = new TarefaRequestDTO("Teste",
                "Teste desc",
                LocalDate.of(2029, 12, 21),
                Status.PENDENTE,
                null);
        Tarefa tarefaSalva = TestDataFactory.criarTarefaFake(1L, tarefa, null);
        when(tarefaRepository.findById(1L)).thenReturn(Optional.of(tarefaSalva));
        when(tarefaRepository.save(any(Tarefa.class))).thenReturn(tarefaSalva);
        TarefaRequestDTO tarefaAtualizada = new TarefaRequestDTO("Teste Update",
                "Teste update",
                LocalDate.of(2027,11,20),
                Status.EM_ANDAMENTO,
                categoriaSalva.getId());
        TarefaResponseDTO resultado = tarefaService.atualizar(1L, tarefaAtualizada);
        assertThat(resultado.status()).isEqualTo(Status.EM_ANDAMENTO);
        assertThat(resultado.categoriaNome()).isEqualTo("Categoria Teste");
        assertThat(resultado.titulo()).isEqualTo("Teste Update");
        assertThat(resultado.descricao()).isEqualTo("Teste update");
        assertThat(resultado.prazo()).isEqualTo(LocalDate.of(2027, 11, 20));
    }

    @Test
    @DisplayName("Should throw an exception when task id doesn't exist")
    void atualizarCase2(){
        when(tarefaRepository.findById(1L)).thenReturn(Optional.empty());
        TarefaRequestDTO tarefa = new TarefaRequestDTO("Teste",
                "Teste desc",
                LocalDate.of(2029, 12, 21),
                Status.PENDENTE,
                null);
        assertThatExceptionOfType(RecursoNaoEncontradoException.class)
                .isThrownBy(() -> tarefaService.atualizar(1L, tarefa))
                .withMessage("Tarefa não encontrada");
        verify(tarefaRepository, never()).save(any(Tarefa.class));
    }

    @Test
    @DisplayName("Should update the task successfully even without a category")
    void atualizarCase3() {
        CategoriaRequestDTO categoria = new CategoriaRequestDTO("Categoria Teste");
        Categoria categoriaSalva = TestDataFactory.criarCategoriaFake(1L, categoria);
        TarefaRequestDTO tarefa = new TarefaRequestDTO("Teste",
                "Teste desc",
                LocalDate.of(2029, 12, 21),
                Status.PENDENTE,
                1L);
        Tarefa tarefaSalva = TestDataFactory.criarTarefaFake(1L, tarefa, categoriaSalva);
        when(tarefaRepository.findById(1L)).thenReturn(Optional.of(tarefaSalva));
        when(tarefaRepository.save(any(Tarefa.class))).thenReturn(tarefaSalva);
        TarefaRequestDTO tarefaAtualizada = new TarefaRequestDTO("Teste Update",
                "Teste update",
                LocalDate.of(2027,11,20),
                Status.EM_ANDAMENTO,
                null);
        TarefaResponseDTO resultado = tarefaService.atualizar(1L, tarefaAtualizada);
        assertThat(resultado.status()).isEqualTo(Status.EM_ANDAMENTO);
        assertThat(resultado.categoriaNome()).isEqualTo("Sem categoria");
        assertThat(resultado.titulo()).isEqualTo("Teste Update");
        assertThat(resultado.descricao()).isEqualTo("Teste update");
        assertThat(resultado.prazo()).isEqualTo(LocalDate.of(2027, 11, 20));
    }

    @Test
    @DisplayName("Should throw an exception when category id doesn't exist on update")
    void atualizarCase4() {
        TarefaRequestDTO tarefaOriginal = new TarefaRequestDTO("Teste",
                "Teste desc",
                LocalDate.of(2029, 12, 21),
                Status.PENDENTE,
                null);
        Tarefa tarefaSalva = TestDataFactory.criarTarefaFake(1L, tarefaOriginal, null);
        when(tarefaRepository.findById(1L)).thenReturn(Optional.of(tarefaSalva));
        when(categoriaRepository.findById(1L)).thenReturn(Optional.empty());

        TarefaRequestDTO tarefaAtualizada = new TarefaRequestDTO("Teste Update",
                "Teste update",
                LocalDate.of(2027, 11, 20),
                Status.EM_ANDAMENTO,
                1L);

        assertThatExceptionOfType(RecursoNaoEncontradoException.class)
                .isThrownBy(() -> tarefaService.atualizar(1L, tarefaAtualizada))
                .withMessage("Categoria não encontrada");

        verify(tarefaRepository, never()).save(any(Tarefa.class));
    }

    @Test
    @DisplayName("Should update status successfully")
    void atualizarStatus() {
        TarefaRequestDTO tarefa = new TarefaRequestDTO("Teste",
                "Teste desc",
                LocalDate.of(2029, 12, 21),
                Status.PENDENTE,
                null);
        Tarefa tarefaSalva = TestDataFactory.criarTarefaFake(1L, tarefa, null);
        when(tarefaRepository.findById(1L)).thenReturn(Optional.of(tarefaSalva));
        when(tarefaRepository.save(any(Tarefa.class))).thenReturn(tarefaSalva);
        TarefaResponseDTO resultado =  tarefaService.atualizarStatus(1L, Status.EM_ANDAMENTO);
        assertThat(resultado.status()).isEqualTo(Status.EM_ANDAMENTO);
    }

    @Test
    @DisplayName("Should throw an exception when task id doesn't exist when try to update status")
    void atualizarStatusCase2() {
        when(tarefaRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatExceptionOfType(RecursoNaoEncontradoException.class)
                .isThrownBy(() -> tarefaService.atualizarStatus(1L, Status.EM_ANDAMENTO))
                .withMessage("Tarefa não encontrada");
        verify(tarefaRepository, never()).save(any(Tarefa.class));
    }

    @Test
    @DisplayName("Should delete successfully")
    void excluir() {
        TarefaRequestDTO tarefa = new TarefaRequestDTO("Teste",
                "Teste desc",
                LocalDate.of(2029, 12, 21),
                Status.PENDENTE,
                null);
        Tarefa tarefaSalva = TestDataFactory.criarTarefaFake(1L, tarefa, null);
        when(tarefaRepository.findById(1L)).thenReturn(Optional.of(tarefaSalva));
        tarefaService.excluir(1L);
        verify(tarefaRepository).delete(tarefaSalva);
    }

    @Test
    @DisplayName("Should throw an exception when task if doesn't exist when try to delete")
    void excluirCase2() {
        when(tarefaRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatExceptionOfType(RecursoNaoEncontradoException.class).isThrownBy(
                () -> tarefaService.excluir(1L))
                .withMessage("Tarefa não encontrada");
        verify(tarefaRepository, never()).delete(any(Tarefa.class));
    }
}