package junqueira.dev.eduardo.tarefas_api.dto;

import java.time.LocalDateTime;

// Response DTO returns related names plus IDs while avoiding lazy JPA entity serialization.
public record TarefaResponse(
        Integer id,
        Integer utilizadorId,
        Integer categoriaId,
        String categoria,
        Integer prioridadeId,
        String prioridade,
        Integer prioridadeNivel,
        String titulo,
        String descricao,
        Boolean concluida,
        LocalDateTime criadaEm,
        LocalDateTime deadline,
        String criador
) {}
