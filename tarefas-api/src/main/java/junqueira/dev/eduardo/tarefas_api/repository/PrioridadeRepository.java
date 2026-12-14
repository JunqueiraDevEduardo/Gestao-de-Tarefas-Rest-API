package junqueira.dev.eduardo.tarefas_api.repository;

import junqueira.dev.eduardo.tarefas_api.model.Prioridade;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PrioridadeRepository extends JpaRepository<Prioridade, Integer> {
    List<Prioridade> findAllByOrderByNivelAsc();
}