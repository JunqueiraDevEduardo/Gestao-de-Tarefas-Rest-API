package junqueira.dev.eduardo.tarefas_api.repository;

import junqueira.dev.eduardo.tarefas_api.model.Utilizador;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UtilizadorRepository extends JpaRepository<Utilizador, Integer> {
    Optional<Utilizador> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}