package br.com.motta.tarefas.controller;

import br.com.motta.tarefas.dto.TarefaRequestDTO;
import br.com.motta.tarefas.dto.TarefaResponseDTO;
import br.com.motta.tarefas.model.Status;
import br.com.motta.tarefas.service.TarefaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tarefas")
public class TarefaController {

    private final TarefaService tarefaService;

    public TarefaController(TarefaService tarefaService) {
        this.tarefaService = tarefaService;
    }

    @PostMapping
    @Tag(name = "Criar Tarefa")
    public ResponseEntity<TarefaResponseDTO> criar(@RequestBody @Valid TarefaRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tarefaService.criar(dto));
    }

    @GetMapping
    @Tag(name = "Listar Tarefas")
    public ResponseEntity<List<TarefaResponseDTO>> listar() {
        return ResponseEntity.ok(tarefaService.listar());
    }

    @GetMapping("/categoria/{categoriaId}")
    @Tag(name = "Listar Tarefas por Categoria")
    public ResponseEntity<List<TarefaResponseDTO>> listarPorCategoria(@PathVariable Long categoriaId) {
        return ResponseEntity.ok(tarefaService.listarPorCategoria(categoriaId));
    }

    @GetMapping("/status/{status}")
    @Tag(name = "Listar Tarefas por Status")
    public ResponseEntity<List<TarefaResponseDTO>> listarPorStatus(@PathVariable Status status) {
        return ResponseEntity.ok(tarefaService.listarPorStatus(status));
    }

    @PutMapping("/{id}")
    @Tag(name = "Atualizar Tarefa")
    public ResponseEntity<TarefaResponseDTO> atualizar(@PathVariable Long id, @RequestBody @Valid TarefaRequestDTO dto) {
        return ResponseEntity.ok(tarefaService.atualizar(id, dto));
    }

    @PatchMapping("/{id}/{status}")
    @Tag(name = "Atualizar apenas Status da Tarefa")
    public ResponseEntity<TarefaResponseDTO> atualizarStatus(@PathVariable Long id, @PathVariable Status status) {
        return ResponseEntity.ok(tarefaService.atualizarStatus(id, status));
    }

    @DeleteMapping("/{id}")
    @Tag(name = "Excluir Tarefa")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        tarefaService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
