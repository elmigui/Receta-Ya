package cl.duoc.recetas.service;

import cl.duoc.recetas.model.EstadoReserva;
import cl.duoc.recetas.model.ReservaStock;
import cl.duoc.recetas.repository.ReservaStockRepository;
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
    public List<ReservaStock> listarPendientes() {
        return reservaRepository.buscarPorEstado(EstadoReserva.PENDIENTE);
    }
}
