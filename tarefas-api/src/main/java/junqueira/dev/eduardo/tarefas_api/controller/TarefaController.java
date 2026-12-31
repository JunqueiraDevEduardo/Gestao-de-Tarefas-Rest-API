package junqueira.dev.eduardo.tarefas_api.controller;

import jakarta.validation.Valid;
import junqueira.dev.eduardo.tarefas_api.dto.TarefaRequest;
import junqueira.dev.eduardo.tarefas_api.dto.TarefaResponse;
import junqueira.dev.eduardo.tarefas_api.model.Categoria;
import junqueira.dev.eduardo.tarefas_api.model.Prioridade;
import junqueira.dev.eduardo.tarefas_api.model.Tarefa;
import junqueira.dev.eduardo.tarefas_api.model.Utilizador;
import junqueira.dev.eduardo.tarefas_api.repository.CategoriaRepository;
import junqueira.dev.eduardo.tarefas_api.repository.PrioridadeRepository;
import junqueira.dev.eduardo.tarefas_api.repository.TarefaRepository;
import junqueira.dev.eduardo.tarefas_api.repository.UtilizadorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/tarefas")
@Transactional(readOnly = true)
public class TarefaController {

    private final TarefaRepository tarefaRepository;
    private final UtilizadorRepository utilizadorRepository;
    private final CategoriaRepository categoriaRepository;
    private final PrioridadeRepository prioridadeRepository;

    public TarefaController(TarefaRepository tarefaRepository,
                            UtilizadorRepository utilizadorRepository,
                            CategoriaRepository categoriaRepository,
                            PrioridadeRepository prioridadeRepository) {
        // Inject repositories once and keep all ownership decisions in this controller.
        this.tarefaRepository = tarefaRepository;
        this.utilizadorRepository = utilizadorRepository;
        this.categoriaRepository = categoriaRepository;
        this.prioridadeRepository = prioridadeRepository;
    }

    @GetMapping
    public List<TarefaResponse> list(Authentication authentication) {
        // Admins see every task; standard users see only tasks assigned to their account.
        Utilizador utilizador = currentUser(authentication);
        List<Tarefa> tarefas = utilizador.getPapel() == Utilizador.Papel.ADMIN
                ? tarefaRepository.findAllByOrderByIdAsc()
                : tarefaRepository.findByUtilizadorIdOrderByIdAsc(utilizador.getId());
        return tarefas.stream().map(this::toResponse).toList();
    }

    @PostMapping
    @Transactional
    public ResponseEntity<TarefaResponse> create(Authentication authentication,
                                                 @Valid @RequestBody TarefaRequest request) {
        // Every created task belongs to the authenticated principal.
        Utilizador utilizador = currentUser(authentication);
        Tarefa tarefa = new Tarefa();
        applyRequest(tarefa, request);
        tarefa.setUtilizador(utilizador);
        if (tarefa.getConcluida() == null) {
            tarefa.setConcluida(false);
        }
        Tarefa saved = tarefaRepository.save(tarefa);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @PutMapping("/{id}")
    @Transactional
    public TarefaResponse update(Authentication authentication,
                                 @PathVariable Integer id,
                                 @Valid @RequestBody TarefaRequest request) {
        // Admins may update any task; standard users may update only their own task.
        Utilizador utilizador = currentUser(authentication);
        Tarefa tarefa = utilizador.getPapel() == Utilizador.Papel.ADMIN
                ? tarefaRepository.findById(id).orElseThrow(() -> notFound(id))
                : tarefaRepository.findByIdAndUtilizadorId(id, utilizador.getId())
                        .orElseThrow(() -> notFound(id));
        applyRequest(tarefa, request);
        return toResponse(tarefaRepository.save(tarefa));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        // Delete is method-guarded and also restricted in SecurityConfig.
        if (!tarefaRepository.existsById(id)) {
            throw notFound(id);
        }
        tarefaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void applyRequest(Tarefa tarefa, TarefaRequest request) {
        tarefa.setTitulo(request.titulo());
        tarefa.setDescricao(request.descricao());
        if (request.concluida() != null) {
            tarefa.setConcluida(request.concluida());
        }
        tarefa.setDeadline(request.deadline());

        // Resolve optional foreign keys explicitly so invalid IDs return 404 instead of 500.
        tarefa.setCategoria(request.categoriaId() == null ? null
                : categoriaRepository.findById(request.categoriaId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Categoria não encontrada")));
        tarefa.setPrioridade(request.prioridadeId() == null ? null
                : prioridadeRepository.findById(request.prioridadeId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Prioridade não encontrada")));
    }

    private Utilizador currentUser(Authentication authentication) {
        // Authentication.getName contains the JWT subject (username).
        return utilizadorRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Utilizador não encontrado"));
    }

    private ResponseStatusException notFound(Integer id) {
        // Shared 404 factory keeps missing-task responses consistent.
        return new ResponseStatusException(HttpStatus.NOT_FOUND,
                "Tarefa não encontrada: " + id);
    }

    private TarefaResponse toResponse(Tarefa tarefa) {
        // Convert JPA relations to scalar response fields to prevent lazy-loading JSON errors.
        Categoria categoria = tarefa.getCategoria();
        Prioridade prioridade = tarefa.getPrioridade();
        return new TarefaResponse(
                tarefa.getId(),
                tarefa.getUtilizador().getId(),
                categoria == null ? null : categoria.getId(),
                categoria == null ? null : categoria.getNome(),
                prioridade == null ? null : prioridade.getId(),
                prioridade == null ? null : prioridade.getNome(),
                prioridade == null ? null : prioridade.getNivel(),
                tarefa.getTitulo(),
                tarefa.getDescricao(),
                tarefa.getConcluida(),
                tarefa.getCriadaEm(),
                tarefa.getDeadline(),
                tarefa.getUtilizador().getUsername());
    }
}