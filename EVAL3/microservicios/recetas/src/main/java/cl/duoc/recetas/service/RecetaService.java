package cl.duoc.recetas.service;

import cl.duoc.recetas.dto.DetalleRecetaRequest;
import cl.duoc.recetas.dto.RecetaRequest;
import cl.duoc.recetas.model.DetalleReceta;
import cl.duoc.recetas.model.DetalleReserva;
import cl.duoc.recetas.model.EstadoReceta;
import cl.duoc.recetas.model.EstadoReserva;
import cl.duoc.recetas.model.Paciente;
import cl.duoc.recetas.model.Receta;
import cl.duoc.recetas.model.ReservaStock;
import cl.duoc.recetas.model.Sucursal;
import cl.duoc.recetas.repository.PacienteRepository;
import cl.duoc.recetas.repository.RecetaRepository;
import cl.duoc.recetas.repository.ReservaStockRepository;
import cl.duoc.recetas.repository.SucursalRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class RecetaService {

    private final RecetaRepository recetaRepository;
    private final PacienteRepository pacienteRepository;
    private final SucursalRepository sucursalRepository;
    private final ReservaStockRepository reservaRepository;
    private final ReservaEventPublisher reservaEventPublisher;

    public RecetaService(RecetaRepository recetaRepository,
                         PacienteRepository pacienteRepository,
                         SucursalRepository sucursalRepository,
                         ReservaStockRepository reservaRepository,
                         ReservaEventPublisher reservaEventPublisher) {
        this.recetaRepository = recetaRepository;
        this.pacienteRepository = pacienteRepository;
        this.sucursalRepository = sucursalRepository;
        this.reservaRepository = reservaRepository;
        this.reservaEventPublisher = reservaEventPublisher;
    }

    @Transactional(readOnly = true)
    public List<Receta> listar() {
        return recetaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Receta buscar(Long id) {
        return obtener(id);
    }

    @Transactional
    public Receta emitir(RecetaRequest datos) {
        Receta receta = new Receta();
        aplicarDatos(receta, datos);
        receta.setFEmision(LocalDateTime.now());
        receta.setEstado(EstadoReceta.PENDIENTE_RESERVA);
        receta.setCodigo(generarCodigo());

        Receta guardada = recetaRepository.save(receta);
        ReservaStock reserva = crearReserva(guardada);
        reservaEventPublisher.publicar(guardada, reserva);
        return guardada;
    }

    @Transactional
    public Receta actualizar(Long id, RecetaRequest datos) {
        Receta receta = obtener(id);
        receta.getDetalles().clear();
        aplicarDatos(receta, datos);
        return recetaRepository.save(receta);
    }

    @Transactional
    public void eliminar(Long id) {
        Receta receta = obtener(id);
        recetaRepository.delete(receta);
    }

    private void aplicarDatos(Receta receta, RecetaRequest datos) {
        Paciente paciente = pacienteRepository.findById(datos.idPaciente())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Paciente no encontrado"));
        Sucursal sucursal = sucursalRepository.findById(datos.idSucursal())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Sucursal no encontrada"));

        receta.setPaciente(paciente);
        receta.setSucursal(sucursal);
        receta.setIdMedico(datos.idMedico());
        receta.setObservacion(datos.observacion());

        for (DetalleRecetaRequest d : datos.detalles()) {
            DetalleReceta detalle = new DetalleReceta();
            detalle.setCantidad(d.cantidad());
            detalle.setIndicaciones(d.indicaciones());
            detalle.setMedicamentoId(d.medicamentoId());
            receta.agregarDetalle(detalle);
        }
    }

    private ReservaStock crearReserva(Receta receta) {
        ReservaStock reserva = new ReservaStock();
        reserva.setEstado(EstadoReserva.PENDIENTE);
        reserva.setFSolicitud(LocalDateTime.now());
        reserva.setRecetaId(receta.getId());
        reserva.setSucursalId(receta.getSucursal().getId());

        for (DetalleReceta detalle : receta.getDetalles()) {
            DetalleReserva linea = new DetalleReserva();
            linea.setCantidad(detalle.getCantidad());
            linea.setMedicamentoId(detalle.getMedicamentoId());
            reserva.agregarDetalle(linea);
        }

        return reservaRepository.save(reserva);
    }

    private String generarCodigo() {
        String codigo;
        do {
            codigo = "REC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (recetaRepository.existsByCodigo(codigo));
        return codigo;
    }

    private Receta obtener(Long id) {
        return recetaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Receta no encontrada"));
    }
}
