package cl.duoc.inventario.service;

import cl.duoc.inventario.model.DetalleReserva;
import cl.duoc.inventario.model.EstadoReserva;
import cl.duoc.inventario.model.Inventario;
import cl.duoc.inventario.model.ReservaStock;
import cl.duoc.inventario.repository.InventarioRepository;
import cl.duoc.inventario.repository.ReservaStockRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ReservaProcesadorService {

    private static final Logger log = LoggerFactory.getLogger(ReservaProcesadorService.class);

    private final ReservaStockRepository reservaRepository;
    private final InventarioRepository inventarioRepository;
    private final JdbcTemplate jdbcTemplate;

    public ReservaProcesadorService(ReservaStockRepository reservaRepository,
                                    InventarioRepository inventarioRepository,
                                    JdbcTemplate jdbcTemplate) {
        this.reservaRepository = reservaRepository;
        this.inventarioRepository = inventarioRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Scheduled(
            initialDelayString = "${app.reservas.intervalo-ms:10000}",
            fixedDelayString = "${app.reservas.intervalo-ms:10000}")
    @Transactional
    public void procesarPendientes() {
        procesarTodas();
    }

    /**
     * Procesa las reservas pendientes y devuelve cuántas se intentaron procesar.
     * Lo invoca la Lambda a través de POST /api/v1/reservas/procesar.
     */
    @Transactional
    public int procesarAhora() {
        return procesarTodas();
    }

    private int procesarTodas() {
        List<ReservaStock> pendientes = reservaRepository.buscarPorEstado(EstadoReserva.PENDIENTE);

        int procesadas = 0;
        for (ReservaStock reserva : pendientes) {
            procesar(reserva);
            procesadas++;
        }
        return procesadas;
    }

    private void procesar(ReservaStock reserva) {
        if (reserva.getSucursalId() == null) {
            marcar(reserva, EstadoReserva.FALLIDA);
            return;
        }

        List<Inventario> inventarios = new ArrayList<>();

        for (DetalleReserva detalle : reserva.getDetalles()) {
            Optional<Inventario> inventario = inventarioRepository
                    .findByMedicamentoIdAndSucursalId(detalle.getMedicamentoId(), reserva.getSucursalId());

            if (inventario.isEmpty()
                    || inventario.get().getStockDisponible() < detalle.getCantidad()) {
                marcar(reserva, EstadoReserva.FALLIDA);
                return;
            }

            inventarios.add(inventario.get());
        }

        int indice = 0;
        for (DetalleReserva detalle : reserva.getDetalles()) {
            Inventario inventario = inventarios.get(indice++);
            inventario.setStockDisponible(inventario.getStockDisponible() - detalle.getCantidad());
            inventario.setStockReservado(inventario.getStockReservado() + detalle.getCantidad());
            inventarioRepository.save(inventario);
        }

        reserva.setEstado(EstadoReserva.PROCESADA);
        reserva.setFProcesamiento(LocalDateTime.now());
        reservaRepository.save(reserva);

        jdbcTemplate.update("update recetas set estado = 'RESERVADA' where id = ?", reserva.getRecetaId());

        log.info("Reserva {} procesada para la receta {}", reserva.getId(), reserva.getRecetaId());
    }

    private void marcar(ReservaStock reserva, EstadoReserva estado) {
        reserva.setEstado(estado);
        reserva.setFProcesamiento(LocalDateTime.now());
        reservaRepository.save(reserva);
        log.warn("Reserva {} marcada como {}", reserva.getId(), estado);
    }
}
