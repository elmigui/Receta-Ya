package cl.duoc.recetas.repository;

import cl.duoc.recetas.model.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PacienteRepository extends JpaRepository<Paciente, Long> {

    boolean existsByRut(String rut);
}
