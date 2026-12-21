package junqueira.dev.eduardo.tarefas_api.controller;

import jakarta.validation.Valid;
import junqueira.dev.eduardo.tarefas_api.config.SecurityProperties;
import junqueira.dev.eduardo.tarefas_api.dto.AuthResponse;
import junqueira.dev.eduardo.tarefas_api.dto.LoginRequest;
import junqueira.dev.eduardo.tarefas_api.dto.RegisterRequest;
import junqueira.dev.eduardo.tarefas_api.dto.UtilizadorResponse;
import junqueira.dev.eduardo.tarefas_api.model.TokenAutenticacao;
import junqueira.dev.eduardo.tarefas_api.model.Utilizador;
import junqueira.dev.eduardo.tarefas_api.repository.TokenAutenticacaoRepository;
import junqueira.dev.eduardo.tarefas_api.repository.UtilizadorRepository;
import junqueira.dev.eduardo.tarefas_api.security.JwtService;
import junqueira.dev.eduardo.tarefas_api.security.PasswordSecurityService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UtilizadorRepository utilizadorRepository;
    private final TokenAutenticacaoRepository tokenRepository;
    private final PasswordSecurityService passwordService;
    private final JwtService jwtService;
    private final SecurityProperties properties;

    public AuthController(UtilizadorRepository utilizadorRepository,
                          TokenAutenticacaoRepository tokenRepository,
                          PasswordSecurityService passwordService,
                          JwtService jwtService,
                          SecurityProperties properties) {
        // Authentication coordinates the database, password migration, and JWT issuance.
        this.utilizadorRepository = utilizadorRepository;
        this.tokenRepository = tokenRepository;
        this.passwordService = passwordService;
        this.jwtService = jwtService;
        this.properties = properties;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        // Public registration is restricted to normal users and rejects duplicate identity fields.
        if (utilizadorRepository.existsByUsername(request.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username já existe");
        }
        if (request.email() != null && !request.email().isBlank()
                && utilizadorRepository.existsByEmail(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email já existe");
        }

        Utilizador utilizador = new Utilizador();
        utilizador.setUsername(request.username());
        utilizador.setNome(request.nome());
        utilizador.setTelefone(request.telefone());
        utilizador.setEmail(request.email());
        utilizador.setPasswordHash(passwordService.hash(request.password()));
        utilizador.setPapel(Utilizador.Papel.UTILIZADOR);
        utilizador.setNivel(1);
        utilizador.setEstado("ATIVO");
        utilizador = utilizadorRepository.save(utilizador);

        AuthResponse response = issueToken(utilizador);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    @Transactional
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        // Reject unknown users and inactive accounts through the same authentication response.
        Utilizador utilizador = utilizadorRepository.findByUsername(request.username())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Credenciais inválidas"));
        if (!"ATIVO".equalsIgnoreCase(utilizador.getEstado())
                || !passwordService.verify(request.password(), utilizador.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas");
        }

        // Legacy PBKDF2 hashes are upgraded transparently after a successful login.
        if (passwordService.needsUpgradeToBcrypt(utilizador.getPasswordHash())) {
            utilizador.setPasswordHash(passwordService.hash(request.password()));
            utilizadorRepository.save(utilizador);
        }
        return issueToken(utilizador);
    }

    @PostMapping("/logout")
    @Transactional
    public Map<String, String> logout(Authentication authentication,
                                      @RequestHeader("Authorization") String authorization) {
        // Logout marks the exact presented JWT as used, preventing its reuse.
        String token = authorization.substring(7);
        TokenAutenticacao stored = tokenRepository.findByToken(token)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Token inválido"));
        stored.setUsado(true);
        tokenRepository.save(stored);
        return Map.of("message", "Logout efetuado");
    }

    @GetMapping("/me")
    public UtilizadorResponse me(Authentication authentication) {
        // Resolve the authenticated username to the complete profile for the client.
        Utilizador utilizador = utilizadorRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Utilizador não encontrado"));
        return toUtilizadorResponse(utilizador);
    }

    private AuthResponse issueToken(Utilizador utilizador) {
        // Generate HS256 JWT and persist the same token for revocation and expiry checks.
        String token = jwtService.generateToken(
                utilizador.getUsername(), utilizador.getPapel().name());
        Instant expiresAt = jwtService.extractExpiration(token);
        LocalDateTime expiresInDatabase =
                LocalDateTime.ofInstant(expiresAt, ZoneOffset.UTC);

        TokenAutenticacao record = new TokenAutenticacao();
        record.setUtilizador(utilizador);
        record.setToken(token);
        record.setUsado(false);
        record.setExpiraEm(expiresInDatabase);
        tokenRepository.save(record);

        return new AuthResponse(
                token,
                properties.getJwt().getExpirationMs(),
                utilizador.getId(),
                utilizador.getUsername(),
                utilizador.getPapel().name());
    }

    private UtilizadorResponse toUtilizadorResponse(Utilizador utilizador) {
        // Password data is never included in API responses.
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
