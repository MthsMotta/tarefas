package br.com.motta.tarefas.repository;

import br.com.motta.tarefas.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}
