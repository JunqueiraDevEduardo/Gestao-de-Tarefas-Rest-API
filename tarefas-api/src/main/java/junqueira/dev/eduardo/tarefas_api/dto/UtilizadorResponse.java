package junqueira.dev.eduardo.tarefas_api.dto;

import java.time.LocalDateTime;

// Utilizador response intentionally omits passwordHash.
public record UtilizadorResponse(
        Integer id,
        String username,
        String nome,
        String telefone,
        String email,
        String papel,
        Integer nivel,
        LocalDateTime dataRegisto,
        String estado
) {}
