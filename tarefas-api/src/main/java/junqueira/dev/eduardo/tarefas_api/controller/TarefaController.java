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
        this.tarefaRepository = tarefaRepository;
        this.utilizadorRepository = utilizadorRepository;
        this.categoriaRepository = categoriaRepository;
        this.prioridadeRepository = prioridadeRepository;
    }

    @GetMapping
    public List<TarefaResponse> list(Authentication authentication) {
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
        Utilizador utilizador = currentUser(authentication);
        Tarefa tarefa = utilizador.getPapel() == Utilizador.Papel.ADMIN
                ? tarefaRepository.findById(id).orElseThrow(() -> notFound(id))
                : tarefaRepository.findByIdAndUtilizadorId(id, utilizador.getId())
                        .orElseThrow(() -> notFound(id));
        applyRequest(tarefa, request);
        return toResponse(tarefaRepository.save(tarefa));
    }

    private void applyRequest(Tarefa tarefa, TarefaRequest request) {
        tarefa.setTitulo(request.titulo());
        tarefa.setDescricao(request.descricao());
        if (request.concluida() != null) {
            tarefa.setConcluida(request.concluida());
        }
        tarefa.setDeadline(request.deadline());

        tarefa.setCategoria(request.categoriaId() == null ? null
                : categoriaRepository.findById(request.categoriaId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Categoria n\u00e3o encontrada")));
        tarefa.setPrioridade(request.prioridadeId() == null ? null
                : prioridadeRepository.findById(request.prioridadeId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Prioridade n\u00e3o encontrada")));
    }

    private Utilizador currentUser(Authentication authentication) {
        return utilizadorRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Utilizador n\u00e3o encontrado"));
    }

    private ResponseStatusException notFound(Integer id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND,
                "Tarefa n\u00e3o encontrada: " + id);
    }

    private TarefaResponse toResponse(Tarefa tarefa) {
        Utilizador criador = tarefa.getUtilizador();
        Categoria categoria = tarefa.getCategoria();
        Prioridade prioridade = tarefa.getPrioridade();
        return new TarefaResponse(
                tarefa.getId(),
                criador == null ? null : criador.getId(),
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
                criador == null ? null : criador.getUsername());
    }
}
