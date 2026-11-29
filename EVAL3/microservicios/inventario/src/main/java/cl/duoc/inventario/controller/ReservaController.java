package cl.duoc.inventario.controller;

import cl.duoc.inventario.model.EstadoReserva;
import cl.duoc.inventario.model.ReservaStock;
import cl.duoc.inventario.service.ReservaProcesadorService;
import cl.duoc.inventario.service.ReservaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/reservas")
public class ReservaController {

    private final ReservaService service;
    private final ReservaProcesadorService procesadorService;

    public ReservaController(ReservaService service,
                             ReservaProcesadorService procesadorService) {
        this.service = service;
        this.procesadorService = procesadorService;
    }

    @PostMapping("/procesar")
    public Map<String, Object> procesar() {
        int procesadas = procesadorService.procesarAhora();
        return Map.of("reservasProcesadas", procesadas);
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
