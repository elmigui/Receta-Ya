package cl.duoc.inventario.controller;

import cl.duoc.inventario.dto.InventarioRequest;
import cl.duoc.inventario.model.Inventario;
import cl.duoc.inventario.service.InventarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/inventarios")
public class InventarioController {

    private final InventarioService service;

    public InventarioController(InventarioService service) {
        this.service = service;
    }

    @GetMapping
    public List<Inventario> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Inventario buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @GetMapping("/sucursal/{sucursalId}")
    public List<Inventario> porSucursal(@PathVariable Long sucursalId) {
        return service.listarPorSucursal(sucursalId);
    }

    @GetMapping("/buscar")
    public Inventario porMedicamentoYSucursal(@RequestParam Long medicamentoId,
                                              @RequestParam Long sucursalId) {
        return service.buscarPorMedicamentoYSucursal(medicamentoId, sucursalId);
    }

    @PostMapping
    public ResponseEntity<Inventario> crear(@Valid @RequestBody InventarioRequest datos) {
        Inventario creado = service.crear(datos);
        return ResponseEntity
                .created(URI.create("/api/v1/inventarios/" + creado.getId()))
                .body(creado);
    }

    @PutMapping("/{id}")
    public Inventario actualizar(@PathVariable Long id,
                                 @Valid @RequestBody InventarioRequest datos) {
        return service.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
