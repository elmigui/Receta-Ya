package cl.duoc.dispensacion.service;

import cl.duoc.dispensacion.dto.DispensarRequest;
import cl.duoc.dispensacion.model.DetalleDispensacion;
import cl.duoc.dispensacion.model.Dispensacion;
import cl.duoc.dispensacion.model.EstadoDispensacion;
import cl.duoc.dispensacion.repository.DispensacionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class DispensacionService {

    private final DispensacionRepository dispensacionRepository;
    private final JdbcTemplate jdbcTemplate;

    public DispensacionService(DispensacionRepository dispensacionRepository,
                               JdbcTemplate jdbcTemplate) {
        this.dispensacionRepository = dispensacionRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public List<Dispensacion> listar() {
        return dispensacionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Dispensacion buscar(Long id) {
        return dispensacionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Dispensación no encontrada"));
    }

    @Transactional
    public Dispensacion dispensar(DispensarRequest datos) {
        List<String> estados = jdbcTemplate.queryForList(
                "select estado from recetas where id = ? for update",
                String.class, datos.recetaId());

        if (estados.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Receta no encontrada");
        }
        if (!"RESERVADA".equals(estados.get(0))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La receta no está en estado RESERVADA (estado actual: " + estados.get(0) + ")");
        }

        Long sucursalId = jdbcTemplate.queryForObject(
                "select id_sucursal from recetas where id = ?",
                Long.class, datos.recetaId());

        List<LineaReceta> lineas = jdbcTemplate.query(
                "select cantidad, id_medicamento from detalle_recetas where id_receta = ? order by id",
                (rs, fila) -> new LineaReceta(rs.getInt("cantidad"), rs.getLong("id_medicamento")),
                datos.recetaId());

        if (lineas.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La receta no tiene medicamentos para dispensar");
        }

        List<StockReservado> stocks = new ArrayList<>();

        for (LineaReceta linea : lineas) {
            List<StockReservado> filas = jdbcTemplate.query(
                    "select id, stock_reservado from inventarios where id_medicamento = ? and id_sucursal = ?",
                    (rs, fila) -> new StockReservado(rs.getLong("id"), rs.getInt("stock_reservado")),
                    linea.medicamentoId(), sucursalId);

            if (filas.isEmpty() || filas.get(0).reservado() < linea.cantidad()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Stock reservado insuficiente para el medicamento " + linea.medicamentoId());
            }

            stocks.add(filas.get(0));
        }

        Dispensacion dispensacion = new Dispensacion();
        dispensacion.setFDispensacion(LocalDateTime.now());
        dispensacion.setEstado(EstadoDispensacion.REALIZADA);
        dispensacion.setRecetaId(datos.recetaId());
        dispensacion.setIdFarmaceutico(datos.idFarmaceutico());

        int indice = 0;
        for (LineaReceta linea : lineas) {
            StockReservado stock = stocks.get(indice++);

            jdbcTemplate.update(
                    "update inventarios set stock_reservado = stock_reservado - ? where id = ?",
                    linea.cantidad(), stock.inventarioId());

            DetalleDispensacion detalle = new DetalleDispensacion();
            detalle.setCantidad(linea.cantidad());
            detalle.setMedicamentoId(linea.medicamentoId());
            dispensacion.agregarDetalle(detalle);
        }

        jdbcTemplate.update("update recetas set estado = 'DISPENSADA' where id = ?", datos.recetaId());

        return dispensacionRepository.save(dispensacion);
    }

    @Transactional
    public Dispensacion actualizarEstado(Long id, EstadoDispensacion estado) {
        Dispensacion dispensacion = buscar(id);
        dispensacion.setEstado(estado);
        return dispensacionRepository.save(dispensacion);
    }

    @Transactional
    public void eliminar(Long id) {
        Dispensacion dispensacion = buscar(id);
        dispensacionRepository.delete(dispensacion);
    }

    private record LineaReceta(Integer cantidad, Long medicamentoId) {
    }

    private record StockReservado(Long inventarioId, Integer reservado) {
    }
}
