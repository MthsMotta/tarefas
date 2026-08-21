package br.com.motta.tarefas.service;


import br.com.motta.tarefas.dto.CategoriaRequestDTO;
import br.com.motta.tarefas.dto.CategoriaResponseDTO;
import br.com.motta.tarefas.exception.RecursoNaoEncontradoException;
import br.com.motta.tarefas.mapper.CategoriaMapper;
import br.com.motta.tarefas.model.Categoria;
import br.com.motta.tarefas.repository.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaServiceImpl(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }


    @Override
    public CategoriaResponseDTO criar(CategoriaRequestDTO dto) {
        Categoria categoria = CategoriaMapper.toEntity(dto);
        Categoria salva = categoriaRepository.save(categoria);
        return CategoriaMapper.toDTO(salva);
    }

    @Override
    public List<CategoriaResponseDTO> listar() {
        List<Categoria> categorias = categoriaRepository.findAll();
        return categorias.stream().map(CategoriaMapper::toDTO).toList();
    }

    @Override
    @Transactional
    public CategoriaResponseDTO atualizar(Long id, CategoriaRequestDTO dto) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada"));
        categoria.setNome(dto.nome());
        Categoria atualizada = categoriaRepository.save(categoria);
        return CategoriaMapper.toDTO(atualizada);
    }

    @Override
    public void excluir(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada"));
        categoriaRepository.delete(categoria);
    }
}
