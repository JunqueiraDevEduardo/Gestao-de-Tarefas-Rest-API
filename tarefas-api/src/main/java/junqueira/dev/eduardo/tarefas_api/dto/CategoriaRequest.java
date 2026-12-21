package junqueira.dev.eduardo.tarefas_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Administrative category creation payload.
public record CategoriaRequest(
        @NotBlank @Size(max = 50) String nome,
        @Size(max = 255) String descricao
) {}
