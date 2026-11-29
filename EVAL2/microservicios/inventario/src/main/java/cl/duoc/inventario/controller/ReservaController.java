package cl.duoc.inventario.controller;

import cl.duoc.inventario.model.EstadoReserva;
import cl.duoc.inventario.model.ReservaStock;
import cl.duoc.inventario.service.ReservaService;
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
        return service.listarPorEstado(EstadoReserva.PENDIENTE);
    }

    @GetMapping("/procesadas")
    public List<ReservaStock> procesadas() {
        return service.listarPorEstado(EstadoReserva.PROCESADA);
    }

    @GetMapping("/fallidas")
    public List<ReservaStock> fallidas() {
        return service.listarPorEstado(EstadoReserva.FALLIDA);
    }
}
