package junqueira.dev.eduardo.tarefas_api.repository;

import junqueira.dev.eduardo.tarefas_api.model.TokenAutenticacao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TokenAutenticacaoRepository extends JpaRepository<TokenAutenticacao, Integer> {
    Optional<TokenAutenticacao> findByToken(String token);
}