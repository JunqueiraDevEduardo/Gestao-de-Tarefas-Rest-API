package junqueira.dev.eduardo.tarefas_api.controller;

import jakarta.validation.Valid;
import junqueira.dev.eduardo.tarefas_api.dto.UtilizadorRequest;
import junqueira.dev.eduardo.tarefas_api.dto.UtilizadorResponse;
import junqueira.dev.eduardo.tarefas_api.model.Utilizador;
import junqueira.dev.eduardo.tarefas_api.repository.UtilizadorRepository;
import junqueira.dev.eduardo.tarefas_api.security.PasswordSecurityService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/utilizadores")
@PreAuthorize("hasRole('ADMIN')")
public class UtilizadorController {

    private final UtilizadorRepository repository;
    private final PasswordSecurityService passwordService;

    public UtilizadorController(UtilizadorRepository repository,
                                PasswordSecurityService passwordService) {
        // Administrative account management also needs the shared password hasher.
        this.repository = repository;
        this.passwordService = passwordService;
    }

    @GetMapping
    public List<UtilizadorResponse> list() {
        // Map entities to responses so passwordHash is never exposed.
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @PostMapping
    @Transactional
    public ResponseEntity<UtilizadorResponse> create(
            @Valid @RequestBody UtilizadorRequest request) {
        // Validate uniqueness and parse the role before creating an account.
        if (repository.existsByUsername(request.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username já existe");
        }
        if (request.email() != null && !request.email().isBlank()
                && repository.existsByEmail(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email já existe");
        }

        Utilizador.Papel papel;
        try {
            papel = Utilizador.Papel.valueOf(request.papel().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Papel inválido");
        }

        Utilizador utilizador = new Utilizador();
        utilizador.setUsername(request.username());
        utilizador.setNome(request.nome());
        utilizador.setTelefone(request.telefone());
        utilizador.setEmail(request.email());
        utilizador.setPasswordHash(passwordService.hash(request.password()));
        utilizador.setPapel(papel);
        utilizador.setNivel(request.nivel() == null ? 1 : request.nivel());
        utilizador.setEstado(request.estado() == null ? "ATIVO" : request.estado());
        Utilizador saved = repository.save(utilizador);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @PutMapping("/{id}/estado")
    @Transactional
    public UtilizadorResponse updateEstado(Authentication authentication,
                                           @PathVariable Integer id,
                                           @RequestBody Map<String, String> body) {
        // Soft-activation/deactivation preserves historical tasks and audit logs instead of deleting accounts.
        Utilizador utilizador = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Utilizador não encontrado"));

        String novoEstado = body == null ? null : body.get("estado");
        if (novoEstado == null
                || (!"ATIVO".equalsIgnoreCase(novoEstado) && !"INATIVO".equalsIgnoreCase(novoEstado))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Estado deve ser ATIVO ou INATIVO");
        }

        if ("INATIVO".equalsIgnoreCase(novoEstado)
                && utilizador.getUsername().equals(authentication.getName())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Não pode desativar a própria conta");
        }

        utilizador.setEstado(novoEstado.toUpperCase());
        return toResponse(repository.save(utilizador));
    }

    private UtilizadorResponse toResponse(Utilizador utilizador) {
        // Explicit mapping keeps the password hash out of every user response.
        return new UtilizadorResponse(
                utilizador.getId(),
                utilizador.getUsername(),
                utilizador.getNome(),
                utilizador.getTelefone(),
                utilizador.getEmail(),
                utilizador.getPapel().name(),
                utilizador.getNivel(),
                utilizador.getDataRegisto(),
                utilizador.getEstado());
    }
}