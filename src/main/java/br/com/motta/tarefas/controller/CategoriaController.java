package br.com.motta.tarefas.controller;

import br.com.motta.tarefas.dto.CategoriaRequestDTO;
import br.com.motta.tarefas.dto.CategoriaResponseDTO;
import br.com.motta.tarefas.service.CategoriaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }


    @PostMapping
    @Tag(name = "Criar Categoria")
    public ResponseEntity<CategoriaResponseDTO> criar(@Valid @RequestBody CategoriaRequestDTO dto){
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.criar(dto));
    }

    @GetMapping
    @Tag(name = "Listar Categorias")
    public ResponseEntity<List<CategoriaResponseDTO>> listar(){
        return ResponseEntity.status(HttpStatus.OK).body(categoriaService.listar());
    }

    @PutMapping("/{id}")
    @Tag(name = "Atualizar Categoria")
    public ResponseEntity<CategoriaResponseDTO> atualizar(@PathVariable Long id, @Valid @RequestBody CategoriaRequestDTO dto){
        return ResponseEntity.status(HttpStatus.OK).body(categoriaService.atualizar(id,dto));
    }

    @DeleteMapping("/{id}")
    @Tag(name = "Deletar Categoria")
    public ResponseEntity<Void> excluir(@PathVariable Long id){
        categoriaService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
