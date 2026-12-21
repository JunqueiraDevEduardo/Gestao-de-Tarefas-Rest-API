package junqueira.dev.eduardo.tarefas_api.dto;

import jakarta.validation.constraints.NotBlank;

// Login payload is validated before authentication is attempted.
public record LoginRequest(
        @NotBlank(message = "Username é obrigatório") String username,
        @NotBlank(message = "Password é obrigatória") String password
) {}
