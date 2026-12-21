package junqueira.dev.eduardo.tarefas_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Public registration never accepts a role; it always creates a UTILIZADOR account.
public record RegisterRequest(
        @NotBlank @Size(max = 50) String username,
        @Size(max = 50) String nome,
        @Size(max = 15) String telefone,
        @Email @Size(max = 120) String email,
        @NotBlank @Size(min = 6, max = 128) String password
) {}
