package cl.duoc.inventario.service;

import cl.duoc.inventario.model.EstadoReserva;
import cl.duoc.inventario.model.ReservaStock;
import cl.duoc.inventario.repository.ReservaStockRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReservaService {

    private final ReservaStockRepository reservaRepository;

    public ReservaService(ReservaStockRepository reservaRepository) {
        this.reservaRepository = reservaRepository;
    }

    @Transactional(readOnly = true)
    public List<ReservaStock> listar() {
        return reservaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<ReservaStock> listarPorEstado(EstadoReserva estado) {
        return reservaRepository.buscarPorEstado(estado);
    }
}
