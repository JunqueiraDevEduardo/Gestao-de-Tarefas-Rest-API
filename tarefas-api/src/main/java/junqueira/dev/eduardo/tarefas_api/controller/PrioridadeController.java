package junqueira.dev.eduardo.tarefas_api.controller;

import junqueira.dev.eduardo.tarefas_api.model.Prioridade;
import junqueira.dev.eduardo.tarefas_api.repository.PrioridadeRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/prioridades")
public class PrioridadeController {

    private final PrioridadeRepository repository;

    public PrioridadeController(PrioridadeRepository repository) {
        // This controller exposes the existing priority lookup table.
        this.repository = repository;
    }

    @GetMapping
    public List<Prioridade> list() {
        // Repository ordering uses the numeric priority level.
        return repository.findAllByOrderByNivelAsc();
    }
}
