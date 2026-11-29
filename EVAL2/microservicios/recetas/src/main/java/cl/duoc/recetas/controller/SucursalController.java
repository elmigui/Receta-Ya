package cl.duoc.recetas.controller;

import cl.duoc.recetas.dto.SucursalRequest;
import cl.duoc.recetas.model.Sucursal;
import cl.duoc.recetas.service.SucursalService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/sucursales")
public class SucursalController {

    private final SucursalService service;

    public SucursalController(SucursalService service) {
        this.service = service;
    }

    @GetMapping
    public List<Sucursal> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Sucursal buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<Sucursal> crear(@Valid @RequestBody SucursalRequest datos) {
        Sucursal creada = service.crear(datos);
        return ResponseEntity
                .created(URI.create("/api/v1/sucursales/" + creada.getId()))
                .body(creada);
    }

    @PutMapping("/{id}")
    public Sucursal actualizar(@PathVariable Long id,
                               @Valid @RequestBody SucursalRequest datos) {
        return service.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
