package cl.duoc.recetas.service;

import cl.duoc.recetas.dto.PacienteRequest;
import cl.duoc.recetas.model.Paciente;
import cl.duoc.recetas.repository.PacienteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PacienteService {

    private final PacienteRepository pacienteRepository;

    public PacienteService(PacienteRepository pacienteRepository) {
        this.pacienteRepository = pacienteRepository;
    }

    @Transactional(readOnly = true)
    public List<Paciente> listar() {
        return pacienteRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Paciente buscar(Long id) {
        return obtener(id);
    }

    @Transactional
    public Paciente crear(PacienteRequest datos) {
        if (pacienteRepository.existsByRut(datos.rut())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un paciente con ese RUT");
        }

        Paciente paciente = new Paciente();
        paciente.setNPaciente(datos.nPaciente());
        paciente.setAPaciente(datos.aPaciente());
        paciente.setFNacimiento(datos.fNacimiento());
        paciente.setFRegistro(LocalDateTime.now());
        paciente.setSexo(datos.sexo());
        paciente.setRut(datos.rut());
        paciente.setEmail(datos.email());
        paciente.setTelefono(datos.telefono());

        return pacienteRepository.save(paciente);
    }

    @Transactional
    public Paciente actualizar(Long id, PacienteRequest datos) {
        Paciente paciente = obtener(id);

        if (!paciente.getRut().equals(datos.rut())
                && pacienteRepository.existsByRut(datos.rut())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un paciente con ese RUT");
        }

        paciente.setNPaciente(datos.nPaciente());
        paciente.setAPaciente(datos.aPaciente());
        paciente.setFNacimiento(datos.fNacimiento());
        paciente.setSexo(datos.sexo());
        paciente.setRut(datos.rut());
        paciente.setEmail(datos.email());
        paciente.setTelefono(datos.telefono());

        return pacienteRepository.save(paciente);
    }

    @Transactional
    public void eliminar(Long id) {
        Paciente paciente = obtener(id);
        pacienteRepository.delete(paciente);
    }

    private Paciente obtener(Long id) {
        return pacienteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Paciente no encontrado"));
    }
}
