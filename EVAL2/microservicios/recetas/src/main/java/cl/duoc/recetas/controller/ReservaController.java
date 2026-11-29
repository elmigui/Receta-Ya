package cl.duoc.recetas.controller;

import cl.duoc.recetas.model.ReservaStock;
import cl.duoc.recetas.service.ReservaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reservas")
public class ReservaController {

    private final ReservaService service;

    public ReservaController(ReservaService service) {
        this.service = service;
    }

    @GetMapping
    public List<ReservaStock> listar() {
        return service.listar();
    }

    @GetMapping("/pendientes")
    public List<ReservaStock> pendientes() {
        return service.listarPendientes();
    }
}
