package cl.duoc.recetas.controller;

import cl.duoc.recetas.dto.PacienteRequest;
import cl.duoc.recetas.model.Paciente;
import cl.duoc.recetas.service.PacienteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/pacientes")
public class PacienteController {

    private final PacienteService service;

    public PacienteController(PacienteService service) {
        this.service = service;
    }

    @GetMapping
    public List<Paciente> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Paciente buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<Paciente> crear(@Valid @RequestBody PacienteRequest datos) {
        Paciente creado = service.crear(datos);
        return ResponseEntity
                .created(URI.create("/api/v1/pacientes/" + creado.getId()))
                .body(creado);
    }

    @PutMapping("/{id}")
    public Paciente actualizar(@PathVariable Long id,
                               @Valid @RequestBody PacienteRequest datos) {
        return service.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
