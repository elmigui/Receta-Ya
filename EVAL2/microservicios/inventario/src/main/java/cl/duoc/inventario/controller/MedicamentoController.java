package cl.duoc.inventario.controller;

import cl.duoc.inventario.dto.MedicamentoRequest;
import cl.duoc.inventario.model.Medicamento;
import cl.duoc.inventario.service.MedicamentoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/medicamentos")
public class MedicamentoController {

    private final MedicamentoService service;

    public MedicamentoController(MedicamentoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Medicamento> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Medicamento buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<Medicamento> crear(@Valid @RequestBody MedicamentoRequest datos) {
        Medicamento creado = service.crear(datos);
        return ResponseEntity
                .created(URI.create("/api/v1/medicamentos/" + creado.getId()))
                .body(creado);
    }

    @PutMapping("/{id}")
    public Medicamento actualizar(@PathVariable Long id,
                                  @Valid @RequestBody MedicamentoRequest datos) {
        return service.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
