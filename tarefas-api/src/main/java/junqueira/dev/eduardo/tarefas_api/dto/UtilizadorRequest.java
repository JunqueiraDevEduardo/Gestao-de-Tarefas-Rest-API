package junqueira.dev.eduardo.tarefas_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Administrative account creation uses the same identity fields as public registration.
public record UtilizadorRequest(
        @NotBlank @Size(max = 50) String username,
        @Size(max = 50) String nome,
        @Size(max = 15) String telefone,
        @Email @Size(max = 120) String email,
        @NotBlank @Size(min = 6, max = 128) String password,
        @NotBlank String papel,
        Integer nivel,
        String estado
) {}
