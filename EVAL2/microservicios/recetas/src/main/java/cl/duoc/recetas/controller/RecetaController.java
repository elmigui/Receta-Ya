package cl.duoc.recetas.controller;

import cl.duoc.recetas.dto.RecetaRequest;
import cl.duoc.recetas.model.Receta;
import cl.duoc.recetas.service.RecetaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/recetas")
public class RecetaController {

    private final RecetaService service;

    public RecetaController(RecetaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Receta> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Receta buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<Receta> emitir(@Valid @RequestBody RecetaRequest datos) {
        Receta creada = service.emitir(datos);
        return ResponseEntity
                .created(URI.create("/api/v1/recetas/" + creada.getId()))
                .body(creada);
    }

    @PutMapping("/{id}")
    public Receta actualizar(@PathVariable Long id,
                             @Valid @RequestBody RecetaRequest datos) {
        return service.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
