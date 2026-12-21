package junqueira.dev.eduardo.tarefas_api.dto;

// Authentication response exposes the JWT and the identity selected for the client.
public record AuthResponse(
        String token,
        long expiresIn,
        Integer utilizadorId,
        String username,
        String papel
) {}
