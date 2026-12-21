package junqueira.dev.eduardo.tarefas_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

// Input DTO keeps request validation and optional category/priority IDs out of the entity.
public record TarefaRequest(
        @NotBlank @Size(max = 100) String titulo,
        @Size(max = 10000) String descricao,
        Boolean concluida,
        Integer categoriaId,
        Integer prioridadeId,
        LocalDateTime deadline
) {}
