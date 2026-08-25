package br.com.motta.tarefas.service;

import br.com.motta.tarefas.dto.CategoriaRequestDTO;
import br.com.motta.tarefas.dto.CategoriaResponseDTO;
import br.com.motta.tarefas.exception.RecursoNaoEncontradoException;
import br.com.motta.tarefas.model.Categoria;
import br.com.motta.tarefas.repository.CategoriaRepository;
import br.com.motta.tarefas.util.TestDataFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceImplTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaServiceImpl categoriaService;

    @Test
    @DisplayName("Should create category successfully")
    void criar() {
        CategoriaRequestDTO dto = new CategoriaRequestDTO("Trabalho");
        Categoria categoriaSalva = TestDataFactory.criarCategoriaFake(1L, dto);

        when(categoriaRepository.save(any(Categoria.class))).thenReturn(categoriaSalva);

        CategoriaResponseDTO resultado = categoriaService.criar(dto);

        assertThat(resultado.id()).isEqualTo(1L);
        assertThat(resultado.nome()).isEqualTo("Trabalho");
    }

    @Test
    @DisplayName("Should list all categories successfully")
    void listarCase1() {
        CategoriaRequestDTO dto = new CategoriaRequestDTO("Trabalho");
        Categoria categoriaSalva = TestDataFactory.criarCategoriaFake(1L, dto);
        CategoriaRequestDTO dtoDois = new CategoriaRequestDTO("Escola");
        Categoria categoriaSalvaDois = TestDataFactory.criarCategoriaFake(2L, dtoDois);

        when(categoriaRepository.findAll()).thenReturn(List.of(categoriaSalva, categoriaSalvaDois));

        List<CategoriaResponseDTO> resultado = categoriaService.listar();

        assertThat(resultado).hasSize(2);
    }

    @Test
    @DisplayName("Should list all categories successfully even if list is empty")
    void listarCase2() {

        when(categoriaRepository.findAll()).thenReturn(List.of());

        List<CategoriaResponseDTO> resultado = categoriaService.listar();

        assertThat(resultado).isEmpty();
    }

    @Test
    @DisplayName("Should update the category name")
    void atualizar() {
        CategoriaRequestDTO dto = new CategoriaRequestDTO("Trabalho");
        Categoria categoriaSalva = TestDataFactory.criarCategoriaFake(1L, dto);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoriaSalva));

        when(categoriaRepository.save(any(Categoria.class))).thenReturn(categoriaSalva);

        CategoriaRequestDTO dtoDois = new CategoriaRequestDTO("Escola");
        CategoriaResponseDTO categoriaAtualizada = categoriaService.atualizar(1L, dtoDois);

        assertThat(categoriaAtualizada.nome()).isEqualTo("Escola");
    }

    @Test
    @DisplayName("Should not found a category to update")
    void atualizarCase2(){
        when(categoriaRepository.findById(2L)).thenReturn(Optional.empty());

        CategoriaRequestDTO dtoAtualizado = new CategoriaRequestDTO("Escola");

        assertThatExceptionOfType(RecursoNaoEncontradoException.class).isThrownBy(
                () -> categoriaService.atualizar(2L, dtoAtualizado)
        ).withMessage("Categoria não encontrada");
    }

    @Test
    @DisplayName("Should delete the category successfully")
    void excluir() {
        CategoriaRequestDTO dto = new CategoriaRequestDTO("Escola");
        Categoria categoriaSalva = TestDataFactory.criarCategoriaFake(1L, dto);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoriaSalva));
        categoriaService.excluir(1L);
        verify(categoriaRepository, times(1)).delete(categoriaSalva);
    }

    @Test
    @DisplayName("Should not find category id to delete")
    void excluirCase2() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatExceptionOfType(RecursoNaoEncontradoException.class).isThrownBy(
                () -> categoriaService.excluir(1L)
        ).withMessage("Categoria não encontrada");
        verify(categoriaRepository, never()).delete(any(Categoria.class));
    }
}