package junqueira.dev.eduardo.tarefas_api.repository;

import junqueira.dev.eduardo.tarefas_api.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {

}