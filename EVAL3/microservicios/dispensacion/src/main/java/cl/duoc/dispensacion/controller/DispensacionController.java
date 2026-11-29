package cl.duoc.dispensacion.controller;

import cl.duoc.dispensacion.dto.DispensacionEstadoRequest;
import cl.duoc.dispensacion.dto.DispensarRequest;
import cl.duoc.dispensacion.model.Dispensacion;
import cl.duoc.dispensacion.service.DispensacionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/dispensaciones")
public class DispensacionController {

    private final DispensacionService service;

    public DispensacionController(DispensacionService service) {
        this.service = service;
    }

    @GetMapping
    public List<Dispensacion> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Dispensacion buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<Dispensacion> dispensar(@Valid @RequestBody DispensarRequest datos) {
        Dispensacion creada = service.dispensar(datos);
        return ResponseEntity
                .created(URI.create("/api/v1/dispensaciones/" + creada.getId()))
                .body(creada);
    }

    @PutMapping("/{id}")
    public Dispensacion actualizarEstado(@PathVariable Long id,
                                         @Valid @RequestBody DispensacionEstadoRequest datos) {
        return service.actualizarEstado(id, datos.estado());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
