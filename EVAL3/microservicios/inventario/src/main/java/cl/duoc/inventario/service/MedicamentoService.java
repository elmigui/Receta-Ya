package cl.duoc.inventario.service;

import cl.duoc.inventario.dto.MedicamentoRequest;
import cl.duoc.inventario.model.EstadoMedicamento;
import cl.duoc.inventario.model.Medicamento;
import cl.duoc.inventario.repository.MedicamentoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class MedicamentoService {

    private final MedicamentoRepository medicamentoRepository;

    public MedicamentoService(MedicamentoRepository medicamentoRepository) {
        this.medicamentoRepository = medicamentoRepository;
    }

    @Transactional(readOnly = true)
    public List<Medicamento> listar() {
        return medicamentoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Medicamento buscar(Long id) {
        return medicamentoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Medicamento no encontrado"));
    }

    @Transactional
    public Medicamento crear(MedicamentoRequest datos) {
        if (medicamentoRepository.existsByNMedicamento(datos.nMedicamento())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un medicamento con este nombre");
        }

        Medicamento nuevo = new Medicamento();
        nuevo.setNMedicamento(datos.nMedicamento());
        nuevo.setDescripcion(datos.descripcion());
        nuevo.setFarmaceutica(datos.farmaceutica());
        nuevo.setPrecio(datos.precio());
        nuevo.setEstado(datos.estado() != null ? datos.estado() : EstadoMedicamento.DISPONIBLE);

        return medicamentoRepository.save(nuevo);
    }

    @Transactional
    public Medicamento actualizar(Long id, MedicamentoRequest datos) {
        Medicamento existente = buscar(id);

        if (!existente.getNMedicamento().equals(datos.nMedicamento())
                && medicamentoRepository.existsByNMedicamento(datos.nMedicamento())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un medicamento con este nombre");
        }

        existente.setNMedicamento(datos.nMedicamento());
        existente.setDescripcion(datos.descripcion());
        existente.setFarmaceutica(datos.farmaceutica());
        existente.setPrecio(datos.precio());
        if (datos.estado() != null) {
            existente.setEstado(datos.estado());
        }

        return medicamentoRepository.save(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        if (!medicamentoRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Medicamento no encontrado");
        }
        medicamentoRepository.deleteById(id);
    }
}
