package junqueira.dev.eduardo.tarefas_api.repository;

import junqueira.dev.eduardo.tarefas_api.model.Tarefa;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TarefaRepository extends JpaRepository<Tarefa, Integer> {
    List<Tarefa> findByUtilizadorIdOrderByIdAsc(Integer utilizadorId);
    List<Tarefa> findAllByOrderByIdAsc();
    Optional<Tarefa> findByIdAndUtilizadorId(Integer id, Integer utilizadorId);
}