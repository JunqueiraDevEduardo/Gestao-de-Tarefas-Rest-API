package junqueira.dev.eduardo.tarefas_api.controller;

import jakarta.validation.Valid;
import junqueira.dev.eduardo.tarefas_api.dto.CategoriaRequest;
import junqueira.dev.eduardo.tarefas_api.model.Categoria;
import junqueira.dev.eduardo.tarefas_api.repository.CategoriaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaRepository repository;

    public CategoriaController(CategoriaRepository repository) {
        // Category data is public to read but guarded for writes.
        this.repository = repository;
    }

    @GetMapping
    public List<Categoria> list() {
        // Return seed and administrator-created categories in database order.
        return repository.findAll();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Categoria> create(@Valid @RequestBody CategoriaRequest request) {
        // Only administrators may create a category.
        Categoria categoria = new Categoria();
        categoria.setNome(request.nome());
        categoria.setDescricao(request.descricao());
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(categoria));
    }
}
