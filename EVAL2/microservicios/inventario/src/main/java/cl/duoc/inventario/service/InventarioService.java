package cl.duoc.inventario.service;

import cl.duoc.inventario.dto.InventarioRequest;
import cl.duoc.inventario.model.Inventario;
import cl.duoc.inventario.repository.InventarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class InventarioService {

    private final InventarioRepository inventarioRepository;

    public InventarioService(InventarioRepository inventarioRepository) {
        this.inventarioRepository = inventarioRepository;
    }

    @Transactional(readOnly = true)
    public List<Inventario> listar() {
        return inventarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Inventario buscar(Long id) {
        return inventarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Inventario no encontrado"));
    }

    @Transactional(readOnly = true)
    public List<Inventario> listarPorSucursal(Long sucursalId) {
        return inventarioRepository.findBySucursalId(sucursalId);
    }

    @Transactional(readOnly = true)
    public Inventario buscarPorMedicamentoYSucursal(Long medicamentoId, Long sucursalId) {
        return inventarioRepository.findByMedicamentoIdAndSucursalId(medicamentoId, sucursalId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No hay inventario para ese medicamento y sucursal"));
    }

    @Transactional
    public Inventario crear(InventarioRequest datos) {
        if (inventarioRepository.existsByMedicamentoIdAndSucursalId(
                datos.medicamentoId(), datos.sucursalId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe inventario para ese medicamento en esa sucursal");
        }

        Inventario inventario = new Inventario();
        inventario.setMedicamentoId(datos.medicamentoId());
        inventario.setSucursalId(datos.sucursalId());
        inventario.setStockDisponible(datos.stockDisponible());
        inventario.setStockReservado(datos.stockReservado() != null ? datos.stockReservado() : 0);

        return inventarioRepository.save(inventario);
    }

    @Transactional
    public Inventario actualizar(Long id, InventarioRequest datos) {
        Inventario existente = buscar(id);

        boolean cambioCombinacion = !existente.getMedicamentoId().equals(datos.medicamentoId())
                || !existente.getSucursalId().equals(datos.sucursalId());

        if (cambioCombinacion && inventarioRepository.existsByMedicamentoIdAndSucursalId(
                datos.medicamentoId(), datos.sucursalId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe inventario para ese medicamento en esa sucursal");
        }

        existente.setMedicamentoId(datos.medicamentoId());
        existente.setSucursalId(datos.sucursalId());
        existente.setStockDisponible(datos.stockDisponible());
        if (datos.stockReservado() != null) {
            existente.setStockReservado(datos.stockReservado());
        }

        return inventarioRepository.save(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        Inventario inventario = buscar(id);
        inventarioRepository.delete(inventario);
    }
}
