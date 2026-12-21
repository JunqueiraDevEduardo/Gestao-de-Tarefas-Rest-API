package junqueira.dev.eduardo.tarefas_api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public Map<String, String> health() {
        // Simple public liveness response for monitoring and smoke tests.
        return Map.of("status", "UP");
    }
}
